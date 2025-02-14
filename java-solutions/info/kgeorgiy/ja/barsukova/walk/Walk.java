package info.kgeorgiy.ja.barsukova.walk;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;


public class Walk {
    private static final String SHA_256 = "SHA-256";
    static final String NULL_HASH = "0".repeat(16);
    private static final int BSIZE = 1 << 16;


    public static void main(String[] args) {
        try {
            validArgs(args);

            final byte[] b = new byte[BSIZE];

            final Path inputFile = createPath(args[0]);
            final Path outputFile = createPath(args[1]);

            createOutputDirectory(outputFile);

            try (BufferedReader bufferedReader = Files.newBufferedReader(inputFile, StandardCharsets.UTF_8)) {
                try (BufferedWriter bufferedWriter = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
                    try {
                        String path;
                        while ((path = bufferedReader.readLine()) != null) {
                            String hash = getFileHash(path, b);
                            writeData(hash, path, bufferedWriter);
                        }
                    } catch (IOException e) {
                        throw new WalkException("Can't read data from input file: " + e.getMessage());
                    }
                } catch (IOException e) {
                    throw new WalkException("Can't open output file: " + outputFile);
                }
            } catch (IOException e) {
                throw new WalkException("Can't open input file: " + inputFile);
            }
        } catch (WalkException e) {
            System.err.println(e.getMessage());
        }
    }


    private static void validArgs(String[] args) throws WalkException {
        if (args == null) {
            throw new WalkException("Usage: java Walk <input file> <output file>");
        }
        if (args.length != 2) {
            throw new WalkException("Expected two file names");
        } if (args[0] == null) {
            throw new WalkException("First null");
        } if (args[1] == null) {
            throw new WalkException("Second null");
        }

    }

    private static Path createPath(String fileName) throws WalkException {
        try {
            return Paths.get(fileName);
        } catch (InvalidPathException e) {
            throw new WalkException("Can't create path of " + fileName + " : " + e.getMessage());
        }
    }

    private static void createOutputDirectory(Path path) throws WalkException {
        try {Path parent = path.getParent();
        if ((parent != null))

                Files.createDirectories(path.getParent());
            } catch (IOException e) {
                throw new WalkException("Can't create path output directory");
            }

    }

    private static String getFileHash(String fileName, byte[] b) throws WalkException{
        Path path;
        try {
            path = Paths.get(fileName);
        } catch (InvalidPathException e) {
            return NULL_HASH;
        }
        try (InputStream is = Files.newInputStream(path)) {
            final MessageDigest messageDigest;

            try {
                messageDigest = MessageDigest.getInstance(SHA_256);
            } catch (NoSuchAlgorithmException e) {
                throw new WalkException(SHA_256 + " algorithm not found: " + e.getMessage());
            }

            int size;
            while ((size = is.read(b)) >= 0) {
                messageDigest.update(b, 0, size);
            }
            return HexFormat.of().formatHex(messageDigest.digest()).substring(0, 16);
        } catch (IOException e) {
            return NULL_HASH;
        }
    }

    private static void writeData(String hash, String path, BufferedWriter bufferedWriter) throws WalkException {
        try {
            bufferedWriter.write(hash + " " + path);
            bufferedWriter.newLine();
        } catch (IOException e) {
            throw new WalkException("Can't write data to output file: " + e.getMessage());
        }
    }

}