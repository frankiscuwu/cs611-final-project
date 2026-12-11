https://www.figma.com/design/lixaWGoKxyLVvnMEsTu9fN/cs611-final-UML?node-id=0-1&p=f&t=Ps8rbOlMoVsxMvRI-0


Each group will present their final project in lieu of a final exam. A presentation schedule will be created as we get closer.


Project requirements (for both projects)

The main requirement is a strong and robust object model.
A strong and easy to use graphical user interface
The data created should be persistent. In other words, if the system goes down and restarts, the data entered should be saved.
60% Implementation and Demonstration
40% Object Design Documentation


How to run (Java 17+, from the project root; FlatLaf in lib/ styles the GUI):

```
javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" GUI.Main
```

On Windows, use `;` instead of `:` in the classpath.


Deliverables:

Read me file
Java source code
Object design document - Documentation of the classes you implemented. Explaining your design choices, object model, object and GUI relationship, benefit of your design.
