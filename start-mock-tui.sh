# !/bin/bash
mvn compile
mvn exec:java -Dexec.mainClass="org.example.gc03.Client.GameClient" -Dexec.args="tcp localhost 40000 TUI"

