==================================================================
PROGETTO LABORATORIO INTERDISCIPLINARE B - TheKnife
Universita degli Studi dell'Insubria
Anno Accademico 2026/2027
Docente: Giovanni Meroni
==================================================================

Autori:
  - Scafidi Michaela     matricola 760101   sede VA
  - Wafo Tene Wilfried Landry   matricola 763687   sede VA
  - Fotso Alex Castany   matricola 762919   sede VA


1. REQUISITI PRELIMINARI
------------------------------------------------------------------
Assicurarsi di avere installato sul proprio sistema:
  - Java Development Kit (JDK) versione 17 o superiore.
  - Apache Maven (versione 3.6 o superiore) se si vuole compilare
    da sorgente.
  - PostgreSQL (versione 14 o superiore) installato e in esecuzione.
  - Sistema operativo Windows, Linux o macOS (multipiattaforma).


2. CONFIGURAZIONE DEL DATABASE
------------------------------------------------------------------
Prima di avviare l'applicazione, e necessario configurare il database.

a) Aprire pgAdmin (o psql) e creare un nuovo database vuoto
   chiamato "theknifedb".

b) Eseguire lo script SQL presente nella cartella:
      db/schema.sql
   Questo creera le tabelle (utenti, ristoranti, recensioni,
   preferiti), i vincoli di integrita, gli indici, la vista
   vista_valutazioni_ristoranti e due utenti di test predefiniti.

   ATTENZIONE: lo script schema.sql ricrea le tabelle da zero
   (DROP TABLE/VIEW IF EXISTS) e rigenera gli hash delle password
   nel nuovo formato PBKDF2 (iterazioni:sale:hash). Pertanto le
   vecchie basi di dati NON sono compatibili con il nuovo hashing
   e vanno ricreate. La tabella ristoranti viene svuotata dallo
   script: per ripopolare i ristoranti e necessario rilanciare
   la utility ImportaMichelin (vedi sezione 5).

c) Creare un file chiamato "db.properties.env" con le credenziali
   del proprio PostgreSQL. Il file ha la seguente struttura:

      db.host=localhost
      db.port=5432
      db.name=theknifedb
      db.user=postgres
      db.password=latuapassword

   Posizione del file:
     - Con Maven: nella cartella principale del progetto (la stessa
       dove si trova il pom.xml padre).
     - Con i file .jar: nella cartella bin/ insieme ai .jar.
     - In alternativa, e possibile inserire le credenziali
       all'avvio del server (vedi sezione 3).
   Il file e inserito nel .gitignore per motivi di sicurezza.


3. AVVIO DELL'APPLICAZIONE
------------------------------------------------------------------
L'applicazione e un sistema Client/Server e richiede l'avvio
separato di Server e Client su due terminali diversi.

METODO A: AVVIO TRAMITE FILE JAR (Consigliato)
I file eseguibili .jar si trovano nella cartella "bin/".
Attenzione: se si usa db.properties.env con i file .jar, il file
deve trovarsi nella cartella bin/. Altrimenti il server chiede
le credenziali all'avvio.

A1) Avvio del Server:
    Aprire un terminale, posizionarsi nella cartella "bin/" ed
    eseguire:
      java -jar serverTK.jar

    Configurazione del DB al volo (opzionale):
      java -jar serverTK.jar --host localhost --port 5432 \
        --db theknifedb --user postgres --password latuapassword

    Oppure, lanciando il server senza argomenti, vengono chieste
    interattivamente le credenziali del DB. Premendo INVIO sul
    campo Host si ricade sul file db.properties.env.

    Il terminale mostra: "Server in ascolto sulla porta 5000".
    Lasciare il terminale aperto.

A2) Avvio del Client (GUI):
    Aprire un NUOVO terminale, posizionarsi in "bin/" ed eseguire:
      java -jar clientTK.jar


METODO B: AVVIO TRAMITE MAVEN (Da codice sorgente)

B1) Compilare l'intero progetto dalla root:
      mvn clean install

B2) Avvio del Server:
      mvn exec:java -pl server "-Dexec.mainClass=theknife.server.ServerMain"

B3) Avvio del Client (GUI) su un nuovo terminale:
      mvn javafx:run -pl client


4. STRUTTURA DELLE CARTELLE
------------------------------------------------------------------
  /bin       -> Contiene i file eseguibili .jar (Server e Client).
  /common    -> Modulo Core: codice sorgente, Model, DAO, logica
                di business, utility (PasswordUtil, ImportaMichelin).
  /server    -> Codice sorgente del server (Socket TCP, concorrenza).
  /client    -> Codice sorgente del client (Interfaccia JavaFX).
  /data      -> Dataset michelin_my_maps.csv (fonte Kaggle).
  /db        -> Script schema.sql per il database.
  /doc       -> Manuale Utente, Manuale Tecnico (PDF), diagrammi
                ER/UML, Javadoc.
  /lib       -> Librerie esterne (vuota: tutto gestito da Maven).
  /pom.xml   -> POM padre Maven multi-modulo.
  /autori.txt -> Cognome, nome, matricola e sede degli autori.
  /README.txt -> Questo file.


5. DATASET MICHELIN (importazione ristoranti)
------------------------------------------------------------------
La classe theknife.util.ImportaMichelin e una utility standalone
per importare il dataset Kaggle data/michelin_my_maps.csv nel
database. Utilizza ON CONFLICT (nome, indirizzo) DO NOTHING per
ignorare i duplicati. Va lanciata dopo aver eseguito schema.sql:

  mvn exec:java -pl common "-Dexec.mainClass=theknife.util.ImportaMichelin"

L'importazione inserisce circa 21.276 ristoranti. Fonte del dataset:
  https://www.kaggle.com/datasets/ngshiheng/michelin-guide-restaurants-2021


6. CREDENZIALI DI TEST PREPOPOLATE
------------------------------------------------------------------
Per provare subito l'applicazione senza registrarsi, lo script
schema.sql inserisce due utenti (password 1234, hash PBKDF2
memorizzato nel formato iterazioni:sale:hash):

  Cliente:     Mario Verdi    username mv12    password 1234
  Ristoratore: Sabrina Sasso  username sabri   password 1234


7. SICUREZZA
------------------------------------------------------------------
- Le password e le risposte alle domande di sicurezza sono cifrate
  con l'algoritmo PBKDF2-HMAC-SHA256 (SecretKeyFactory, 65536
  iterazioni, sale casuale di 16 byte), salvate nel formato
  iterazioni:sale:hash. Resistenti agli attacchi a dizionario e
  alle rainbow table.
- Anti SQL Injection: tutti gli accessi al database usano
  PreparedStatement con parametri posizionali.
- Le credenziali del DB sono in db.properties.env (in .gitignore)
  oppure inseribili all'avvio del server.
- Logging strutturato: tutti gli errori dei DAO, di ServerMain e
  di ClientHandler passano attraverso java.util.logging.


8. DOCUMENTAZIONE
------------------------------------------------------------------
Nella cartella /doc sono presenti:
  - Manuale_Tecnico.pdf
  - Manuale_Utente.pdf
  - Diagrammi ER, UML casi d'uso, classi (PDF)
  - Javadoc generata

==================================================================