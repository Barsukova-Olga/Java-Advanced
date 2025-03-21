package="info/kgeorgiy/ja/barsukova/implementor"
cd ..
javac -cp "../java-advanced-2025/artifacts/*" java-solutions/$package/Implementor.java
jar cfm java-solutions/$package/Implementor.jar scripts/Manifest.txt  java-solutions/$package/Implementor.class
