# MARS-LE startup fix

The original `UndertaleAssembly.jar` was compiled with Java 21 class files. The supplied MARS-LE distribution contains Java 17 class files, so an older Java runtime can fail while MARS is loading the custom-language JAR.

The corrected JAR in this submission is compiled for Java 17. Replace the old file with:

```text
MARS-LE-main/mars/mips/instructions/customlangs/UndertaleAssembly.jar
```

The `.java` file may remain in the same folder, but MARS loads the `.jar` file. Close MARS before replacing the JAR. Keep only one `UndertaleAssembly.jar` in the `customlangs` folder.

Launch MARS from the project root:

```text
java -jar Mars.jar
```

The build scripts now compile with `-source 17 -target 17`. Use JDK 17 or newer. If MARS still fails after replacing the JAR, run the build script again and send the complete terminal error message.
