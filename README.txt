- mydemo-gradle è (oltre ad essere un progetto di prova per alcune tecnologie Java: Kakfa, Dependency Injection, spring-security) il backend che gestisce 
  il catalogo dei libri.
- Si avvia tramite main class java (spring-boot) si interfaccia con un'istanza locale di Elasticsearch (la quale deve essere prima avviata)
- Risponde su http://localhost:8080 al frontend angular (book-library-fronted)
- Se si vuole utilizzare direttamente le api da swagger: http://localhost:8080/swagger-ui/index.html
- Si interfaccia anche con il mdodulo Python (mydemo-ai-service) tramite l'api "chat" il quale deve essere prima avviato sempre in locale tramite l'apposito 
  comando (vedi relativo file README.txt).


NOTE su gradle:

- build.gradle  (LIVELLO PROGETTO)
  Principale file di configurazione di un progetto in gradle è sostanzialmente l'equivalente del pom.xml ed è scritto in Groovy. Qui vengono definiti:
  * I plugin utilizzati.
  * Le dipendenze:
    - implementation	Dipendenza necessaria per compilare e utilizzare il codice
    - api	Dipendenza esposta anche ai progetti che utilizzano la libreria
    - compileOnly	Necessaria solo durante la compilazione
    - runtimeOnly	Necessaria solo durante l'esecuzione
    - testImplementation	Necessaria per compilare i test
    - testRuntimeOnly	Necessaria durante l'esecuzione dei test
  * Le repository da cui scaricare le dipendenze.
  * Le versioni Java.
  * Le operazioni di compilazione.
  * Le attività personalizzate (task).
    - clean	            Elimina la directory build
    - compileJava	      Compila il codice Java
    - processResources	Copia ed elabora le risorse
    - test	            Esegue i test
    - jar	              Genera un JAR
    - build	            Esegue la build completa
    - bootJar	          Genera il JAR eseguibile Spring Boot
    - dependencies	    Mostra l'albero delle dipendenze
    - tasks	            Elenca i task disponibili

- settings.gradle  (LIVELLO PROGETTO)
  Definisce le caratteristiche generali del progetto e, soprattutto, la sua struttura. Ad esempio nel caso di un progetto composto da più moduli:
  rootProject.name = 'my-project'
  include 'backend'
  include 'common'
  include 'client'

- gradle.properties  (LIVELLO PROGETTO)
  Contiene le proprietà utilizzate da gradle
  org.gradle.jvmargs=-Xmx2048m
  org.gradle.parallel=true
  org.gradle.caching=true

- gradle-wrapper.properties  (LIVELLO PROGETTO)
  È un file particolarmente importante perché stabilisce quale versione di Gradle deve essere utilizzata dal progetto.

- gradlew e gradlew.bat  (LIVELLO PROGETTO)
  Sono gli script che permettono di utilizzare Gradle attraverso il Wrapper:
  * gradlew: per Linux e macOS.
  * gradlew.bat: per Windows.
 
- /build  (LIVELLO PROGETTO)
  Contiene i risultati delle operazioni di Gradle:
  * Classi Java compilate.
  * File JAR.
  * Risultati dei test.
  * Altri artefatti generati durante la build.
  È una directory generata automaticamente e normalmente NON va inserita nel repository Git. Sostanzialmente è il corrispettivo di /target in Maven.

- /.gradle/gradle.properties (LIVELLO UTENTE WINDOWS)
Può contenere il riferimento alla directory Java utilizzata (è sostanzialmente un'alternativa alla configurazione della variabile d'ambiente in Windows)
- /.gradle/init.gradle       (LIVELLO UTENTE WINDOWS)
Può contenere informazioni simili a quelle contenute in un settings.xml di Maven


NOTE su Java e gradle:
A. Java installato nel sistema operativo
Su Windows, normalmente Java viene individuato attraverso:
- La variabile d'ambiente JAVA_HOME.
- La variabile PATH.
- java -version
Ad esempio: JAVA_HOME=C:\Program Files\Java\jdk-21

B. Java utilizzato da Gradle stesso
Gradle deve essere eseguito su una JVM compatibile con la versione di Gradle installata.
Normalmente utilizza quella individuata tramite JAVA_HOME o il sistema operativo.
E' possibile però specificare un'altra JVM attraverso il file gradle.properties: org.gradle.java.home=C:/Program Files/Java/jdk-21 sia a livello di 
progetto (gradle.properties interno) sia a livello di Windows /.gradle/gradle.properties (**)

In assenza di configurazioni specifiche, segue sostanzialmente questo meccanismo:
1. Cerca una JVM attraverso JAVA_HOME.
2. Se necessario, può ricorrere al Java individuabile attraverso il PATH.
Quindi si potrebbe avere una situazione del genere:

Configurazione	                    Situazione
JAVA_HOME	                          JDK 21
org.gradle.java.home	              Non configurata
org.gradle.java.installations.paths	JDK 17 e JDK 21
Java Toolchain nel build.gradle	    JDK 17

Il risultato sarebbe:
- Gradle funziona con Java 21.
- Il progetto viene compilato con Java 17.
- I test vengono eseguiti con Java 17, se configurati per utilizzare quella toolchain.

Per fare una verifica: .\gradlew.bat -version

C. Java utilizzato dal progetto: Java Toolchains
Questa è la configurazione che interessa maggiormente quando si vuole stabilire con quale versione Java compilare il progetto.
Nel file build.gradle è possibile dichiarare:
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}
Equivale a dire: per questo progetto utilizza un JDK 17 come toolchain. Occorre però configurare coerentemente in uno dei gradle.properties
il puntamento locale alla specifica o alle specifiche JDK installate in locale tramite la property org.gradle.java.installations.paths ad esempio
org.gradle.java.installations.paths=C:/Program Files/Microsoft/jdk-17.0.21.21-hotspot oppure
org.gradle.java.installations.paths=C:/Java/jdk-17,C:/Java/jdk-21

Per verificare quali JDK gradle riesce effettivamente ad individuare: .\gradlew.bat javaToolchains

D. SourceCompatibility e TargetCompatibility
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
Sono un metodo più tradizionale per configurare la compilazione.
- sourceCompatibility: indica il livello del linguaggio Java accettato.
- targetCompatibility: indica il livello di bytecode generato.

E. Dove si configura Java in VS Code?
Oltre alle configurazioni Gradle, occorre considerare quelle specifiche dell'editor.
VS Code utilizza alcune impostazioni per gestire l'ambiente Java.

Nel settings.json (raggiungibile tramite CTRL+SHIFT+P) globale oppure in quello del workspace si può trovare, ad esempio:
- java.jdt.ls.java.home
Indica il JDK utilizzato dal Java Language Server, cioè il componente che gestisce funzionalità come completamento automatico, analisi del codice e diagnostica.

- java.import.gradle.java.home
Permette di indicare quale JDK utilizzare per eseguire Gradle quando il progetto viene importato attraverso l'integrazione Java di VS Code.
{
    "java.import.gradle.java.home": "C:\\Program Files\\Java\\jdk-21"
}

- java.configuration.runtimes
Permette di dichiarare i JDK disponibili nell'ambiente di sviluppo e associarli alle versioni Java dei progetti.
{
    "java.configuration.runtimes": [
        {
            "name": "JavaSE-17",
            "path": "C:\\Program Files\\Java\\jdk-17"
        },
        {
            "name": "JavaSE-21",
            "path": "C:\\Program Files\\Java\\jdk-21",
            "default": true
        }
    ]
}
Questa configurazione è utile soprattutto quando si gestiscono contemporaneamente progetti con versioni Java differenti.

F. Il Gradle Wrapper: a cosa serve veramente?
Il Gradle Wrapper è un meccanismo che permette a un progetto di utilizzare una specifica versione di Gradle senza che questa debba essere installata 
preventivamente sul computer dello sviluppatore. Ad esempio se uno sviluppatore sta lavorando a un progetto che utilizza Gradle 8.14 ed un altro sta 
lavorando sullo stesso progetto, ma sul suo computer ha installato Gradle 9.7. Se entrambi utilizzassero semplicemente: "gradle build" potrebbero avere 
problemi di compatibilità.

Il Wrapper risolve il problema. Nel progetto è presente il file:
- gradle/wrapper/gradle-wrapper.properties 
che contiene:
- distributionUrl=https\://services.gradle.org/distributions/gradle-8.14-bin.zip
a questo punto:
./gradlew build avrà lo stesso effetto su entrambe le macchine

N.B. 
- gradle build
esegue il task build usando specificatamente la versione di Gradle installata globalmente sul computer e individuata attraverso la variabile PATH (*)
- ./gradlew build oppure .\gradlew.bat build
utilizza invece esplicitamente appunto il Gradle Wrapper presente nel progetto.

La stessa logica vale per tutti gli altri task:
.\gradlew clean
.\gradlew test
.\gradlew bootRun
.\gradlew dependencies

(*) Gradle, come Java o Maven, può essere installato (in modo facoltativo) a livello di sistema operativo.

Supponiamo di averlo scaricato e messo nella directory:
C:\Gradle\gradle-8.14\

Al suo interno (così come Java o come Maven), si troverebbe:
C:\Gradle\gradle-8.14\bin\gradle.bat

Da qualsiasi directory del computer, Windows deve sapere dove trovare gradle.bat. e per questo serve configurare la variabile d'ambiente PATH.
PATH ha la funzione di permettere al sistema operativo di individuare gli eseguibili quando viene digitato un comando da riga di comando.
Ad esempio:
PATH = ...;C:\Gradle\gradle-8.14\bin;... (con eventualmente la configurazione della GRADLE_HOME annessa) esattamente come JAVE e MAVEN
Variabile	        Valore
GRADLE_HOME	      C:\Gradle\gradle-8.14
PATH	            %GRADLE_HOME%\bin

In questo modo srebbe possibile utilizzare il comando: "gradle build"

... ma è consigliato appunto passare per il Wrapper.

(**)
Esitono queste gerarchie di configurazione:
Priorità	              Configurazione
1 (maggiore)	          Parametro da riga di comando -Dorg.gradle.java.home=...
2	gradle.properties     nella directory Gradle utente (.gradle)
3	gradle.properties     nella directory del progetto
4	gradle.properties     nella directory di installazione Gradle

IMPORTANTE:
IN VS Code non sono disponibili i comandi interni come clean, build, build-all presenti ad esempio in Eclipse o IntelliJ. Per la compilazione, la build
etc. si usano sempre Maven o, in questo caso specifico, gradle. L'elenco completo dei comandi gradle è il seguente:

Operazione	                  Comando Gradle
Compilazione	                .\gradlew compileJava
Compilazione test	            .\gradlew compileTestJava
Esecuzione test	              .\gradlew test
Build completa	              .\gradlew build
Pulizia	                      .\gradlew clean
Pulizia + build	              .\gradlew clean build
Creazione JAR	                .\gradlew bootJar
Avvio Spring Boot	            .\gradlew bootRun