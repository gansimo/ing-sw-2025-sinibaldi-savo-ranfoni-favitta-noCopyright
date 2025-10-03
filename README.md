# Final Project of Software Engineering
![Alt Text](src/main/resources/org/example/gc03/gameImages/logo.png)
## Getting Started
Java implementation of the board game Galaxy Trucker (ages 8–99), published by Czech Games Edition and distributed in Italy by Cranio Creations, developed as part of a Bachelor of Science thesis. The project is part of the Software Engineering course at Politecnico di Milano (A.Y. 2024/2025). It involves the design and development of a distributed client-server application in Java, following object-oriented principles and the Model-View-Controller (MVC) design pattern.

Galaxy Trucker is a chaotic space-themed game where players build their own spaceships in real time and then race through a galaxy filled with dangers. It combines fast decision-making with strategic planning, offering a humorous and unpredictable gameplay experience.

## Requirements
* The game requires Java 23 to run.
* To build the project, Maven is required.
* Kitty terminal is suggested to run the TUI version on macOS and Linux, on windows you can use Command Prompt or Powershell.  Do not use IntelliJIdea integrated terminal or similar to run the TUI because it uses jline and it needs a fully functional terminal emulator.

## Features
The features we have realized are listed as follows:
* Base rules ☑️
* Complete rules ☑️
* RMI ☑️
* TCP ☑️
* TUI ☑️
* GUI ☑️

## Advanced Functionality

| Feature | Status |
|---------|--------|
| Tutorial level | ✅ |
| Multiple games | ✅ |
| Persistence for server crash | ✅ |
| Disconnection resilience | ❌ |


## Running the executable
To run the server just issue this command in the console:

```
java -jar GalaxyTrucker-Server.jar <tcp_port> <rmi_port> <saves_path>
```
To run the client just issue this command in the console:

```
java -jar GalaxyTrucker-Client.jar <tcp|rmi> <server_ip> <server_port> <GUI|TUI>
```

## Building the project
If you want to build this project from source code you can go inside src folder and issue the following command
```
mvn package
```
This will compile the code, run tests and create the jar for server and client

The jar files inside the deliverables folder have JavaFX dependency for x86 Mac, so if you have an Apple Silicon Mac, this will run with Rosetta. If you want to rebuild the source code with the dependency for aarch64 to achieve native performance, you will need to modify your pom.xml.

Locate the javafx-graphics dependency (and any other JavaFX module dependencies like javafx-controls, javafx-fxml, etc., if present) and change the classifier from mac to mac-aarch64.

Original (pom.xml):
```
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-graphics</artifactId>
    <version>23.0.2</version>
    <classifier>mac</classifier>
</dependency>
```
Modified for Apple Silicon (pom.xml):
```
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-graphics</artifactId>
    <version>23.0.2</version>
    <classifier>mac-aarch64</classifier>
</dependency>
```

## Docs
In this section you will find all the documentation regarding the project:

### UML diagrams
* High-level Server and Client UML
* Low-level Server and Client UML
* Comunication protocol

### JavaDoc
You can find our JavaDocs in the following [link](./deliverables/javadoc/index.html)

### Tests with Coverage
![alt_text](deliverables/Test_Coverage.png)

## Built with
* Java 23
* IntelliJ IDEA
* JavaFx
* Maven

## Libraries and Plugins

| Libraries/Plugin | Description |
|------------------|-------------|
| **maven** | Project management tool that is based on POM (project object model) |
| **JavaFx** | Java set of graphics and media packages |
| **UML-Generator** | Plugin for autogenerate UML by the source code |
| **Lucidchart** | UML drawing tool for communication's protocol description |

## List of Authors:
* *Leonardo Sinibaldi*
* *Simone Ranfoni*
* *Giorgia Savo*
* *Marzia Favitta*
