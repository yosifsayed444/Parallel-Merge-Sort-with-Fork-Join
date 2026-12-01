This repo for our pp project

to run

javac -d out main/mergesort/\*.java test/mergesort/SequentialMergeSorterTest.java
java -cp out mergesort.SequentialMergeSorterTest
s

Final Version:
to run the program just run the Main.java file 
or 
open the terminal in the project root folder and run:   java -cp target/classes mergesort.Main

if you want to build the program, open the terminal in the project root folder and run:   mvn clean package
it will create a dist folder in the root folder, inside it will be the built program 