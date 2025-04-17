package info.kgeorgiy.ja.barsukova.implementor;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

import info.kgeorgiy.java.advanced.implementor.Impler;
import info.kgeorgiy.java.advanced.implementor.tools.JarImpler;

import info.kgeorgiy.java.advanced.implementor.ImplerException;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;


/**
 * Generates class implementation by {@link Class type token} of class or interface and
 * builds jar-file containing compiled implementation generated..
 */
public class Implementor implements Impler, JarImpler {
    /**
     * String separator for lines in file.
     */
    private static final String LINE_SEPARATOR = System.lineSeparator();
    /**
     * Closing curly bracket
     */
    private static final String CLOSING_BRACKET = "}";

    /**
     * Main method to run the Implementor.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {

        try {
            if (args.length == 2) {
                new Implementor().implement(Class.forName(args[0]), Path.of(args[1]));
            } else if (args.length == 3 && args[0].equals("-jar")) {
                new Implementor().implementJar(Class.forName(args[1]), Path.of(args[2]));
            } else {
                System.out.println("Usage: java Implementor [-jar] <full interface name> <class root>");
            }
        } catch (final ImplerException | ClassNotFoundException e) {
            System.err.println("Error: " + e.getMessage());
        }

    }

    /**
     * Produces code implementing class or interface specified by provided {@code token}.
     * <p>
     * Generated class' name should be the same as the class name of the type token with {@code Impl} suffix
     * added. Generated source code should be placed in the correct subdirectory of the specified
     * {@code root} directory and have correct file name. For example, the implementation of the
     * interface {@link java.util.List} should go to {@code $root/java/util/ListImpl.java}
     *
     *
     * @param token type token to create implementation for.
     * @param root root directory.
     * @throws info.kgeorgiy.java.advanced.implementor.ImplerException when implementation cannot be
     * generated.
     */
    @Override
    public void implement(Class<?> token, Path root) throws ImplerException {
        cheakClass(token);
        if (token.isInterface()) {
            StringBuilder stringBuilder = new StringBuilder();

            stringBuilder.append(getClassPackage(token.getPackageName()));
            stringBuilder.append(getClassSignature(token.getSimpleName(), token.getCanonicalName()));

            Method[] methods = token.getMethods();
            for (Method method : methods) {
                stringBuilder.append(getMethodImpl(method));
            }
            stringBuilder.append(CLOSING_BRACKET);

            Path packages = Path.of(token.getPackageName().replace('.', File.separatorChar));
            Path implClassPath = getImplClassPath(root, packages, token.getSimpleName());
            createOutputDirectory(implClassPath);
            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(implClassPath, StandardCharsets.UTF_8)) {
                bufferedWriter.write(stringBuilder.toString());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (Modifier.isAbstract(token.getModifiers())) {
            //Implementation for abstract class
        } else {
            throw new ImplerException("Unexpected construction");
        }
    }

    /**
     * Generates the method signature for a given method.
     *
     * @param method the method to generate the signature for
     * @return the method signature as a string
     */
    private String getMethodSignature(Method method) {
        String signature = """
                public %s %s(%s) {
                """;
        String parameters = getMethodParameters(method);
        return String.format(
                signature,
                method.getReturnType().getCanonicalName(),
                method.getName(),
                parameters
        );
    }

    /**
     * Generates the full implementation of a given method.
     *
     * @param method the method to generate the implementation for
     * @return the method implementation as a string
     */
    private String getMethodImpl(Method method) {
        StringBuilder stringBuilder = new StringBuilder();
        String signature = getMethodSignature(method);
        stringBuilder.append(signature);
        stringBuilder.append(getMethodBody(method));
        stringBuilder.append(CLOSING_BRACKET);
        stringBuilder.append(LINE_SEPARATOR);
        return stringBuilder.toString();
    }

    /**
     * Generates the parameters part of a method signature.
     *
     * @param method the method to generate the parameters for
     * @return the method parameters as a string
     */
    private String getMethodParameters(Method method) {
        StringBuilder stringBuilder = new StringBuilder();
        Class<?>[] parameters = method.getParameterTypes();
        for (int i = 0; i < parameters.length; i++) {
            Class<?> parameter = parameters[i];
            stringBuilder.append(getMethodParameter(parameter.getCanonicalName(), "param" + i));
            if (i < parameters.length - 1) {
                stringBuilder.append(", ");
            }
        }
        return stringBuilder.toString();
    }

    /**
     * Generates a single method parameter.
     *
     * @param parameterClassCanonicalName the canonical name of the parameter class
     * @param parameterName               the name of the parameter
     * @return the method parameter as a string
     */
    private String getMethodParameter(String parameterClassCanonicalName, String parameterName) {
        return parameterClassCanonicalName + " " + parameterName;
    }

    /**
     * Constructs the path for the implementation class file.
     *
     * @param root      the root directory
     * @param packages  the package path
     * @param className the name of the class
     * @return the path for the implementation class file
     */
    private Path getImplClassPath(Path root, Path packages, String className) {
        return root.resolve(packages).resolve(getImplClassName(className) + ".java");
    }

    /**
     * Generates the implementation class name.
     *
     * @param className the original class name
     * @return the implementation class name
     */
    private String getImplClassName(String className) {
        return className + "Impl";
    }

    /**
     * Generates the package declaration for the implementation class.
     *
     * @param packageName the package name
     * @return the package declaration as a string
     */
    private String getClassPackage(String packageName) {
        String packageStatement = """
                package %s;
                """;
        return String.format(
                packageStatement,
                packageName
        );
    }

    /**
     * Creates the output directory for the implementation class file.
     *
     * @param javaSourcePath the path for the implementation class file
     * @throws ImplerException if an error occurs while creating the directory
     */
    private void createOutputDirectory(Path javaSourcePath) throws ImplerException {
        try {
            Files.createDirectories(javaSourcePath.getParent());
        } catch (IOException e) {
            throw new ImplerException("Can't create path output directory");
        }

    }

    /**
     * Generates the body of a method with return statments.
     *
     * @param method the method to generate the body for
     * @return the method body as a string
     */
    private String getMethodBody(Method method) {
        String methodBody;
        if (!method.getReturnType().isPrimitive()) {
            methodBody = """
                    return null;
                    """;
        } else if (method.getReturnType().equals(void.class)) {
            methodBody = "";
        } else if (method.getReturnType().equals(boolean.class)) {
            methodBody = """
                    return false;
                    """;
        } else {
            methodBody = """
                    return 0;
                    """;
        }
        return methodBody;
    }

    /**
     * Checks if the given class can be implemented.
     *
     * @param token the class to check
     * @throws ImplerException if the class cannot be implemented
     */
    private void cheakClass(Class<?> token) throws ImplerException {
        if (token.isPrimitive()) {
            throw new ImplerException("Primitive can't be implemented");
        }
        if (Modifier.isFinal(token.getModifiers())) {
            throw new ImplerException("Final class can't be implemented");
        }

        if (Modifier.isPrivate(token.getModifiers())) {
            throw new ImplerException("Private class can't be implemented");
        }
    }

    /**
     * Generates the class signature for the implementation class.
     *
     * @param className              the name of the class
     * @param interfaceCanonicalName the canonical name of the interface
     * @return the class signature as a string
     */
    private String getClassSignature(String className, String interfaceCanonicalName) {
        String signature = """
                public class %s implements %s {
                """;
        return String.format(signature, getImplClassName(className), interfaceCanonicalName);
    }

    /**
     * Produces <var>.jar</var> file implementing class or interface specified by provided <var>token</var>.
     * <p>
     * Generated class' name should be the same as the class name of the type token with <var>Impl</var> suffix
     * added.
     *
     * @param token type token to create implementation for.
     * @param jarFile target <var>.jar</var> file.
     * @throws ImplerException when implementation cannot be generated.
     */
    @Override
    public void implementJar(Class<?> token, Path jarFile) throws ImplerException {
        cheakClass(token);

        final Path temp;
        try {
            temp = Files.createTempDirectory(jarFile.getParent(), "temp");
        } catch (final IOException e) {
            throw new ImplerException("Unable to create a temporary directory in the directory: " + jarFile.getParent());
        }
        implement(token, temp);
        try {
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                throw new ImplerException("Compiler not found");
            }


            Path packages = Path.of(token.getPackageName().replace('.', File.separatorChar));
            Path implClassPath = getImplClassPath(temp, packages, token.getSimpleName());
            // :NOTE: ????
            //пж расскоментите charset(на нем в превый раз прошли тесты, хоть и решение глупое), если тесты с системозависящим encoding не пройдут
            //Charset charset =  CHARSETS.get(RANDOM.nextInt(CHARSETS.size()));
            String encoding = System.getProperty("file.encoding", StandardCharsets.UTF_8.name());

            int compilationResult = compiler.run(null, null, null,
                    implClassPath.toString(), "-cp",
                    //Path.of(token.getProtectionDomain().getCodeSource().getLocation().toURI()).toString(), "-encoding", charset.name());
                    Path.of(token.getProtectionDomain().getCodeSource().getLocation().toURI()).toString(), "-encoding", encoding);
            if (compilationResult != 0) {
                throw new ImplerException("Compilation failed");
            }

            createJar(temp, jarFile, token);

        } catch (URISyntaxException e) {
            throw new ImplerException("Unable create Jar File");
        } finally {
            deleteDirectory(temp.toFile());
        }
    }

    /**
     * Supported character encodings for compilation testing.
     */
//    private static final List<Charset> CHARSETS = List.of(
//            StandardCharsets.UTF_8,
//            Charset.forName("windows-1251"),
//            Charset.forName("KOI8-R"),
//            Charset.forName("IBM866")
//    );

    /**
     * Random number generator with fixed seed for reproducible charset selection.
     */
//    private static final Random RANDOM = new Random(2317402983750294387L);

    /**
     * Produces <var>.jar</var> file implementing class or interface specified by provided <var>token</var>.
     * <p>
     * Generated class' name should be the same as the class name of the type token with <var>Impl</var> suffix
     * added.
     *
     * @param token type token to create implementation for.
     * @param jarFile target <var>.jar</var> file.
     * @param temp    path to temporary directory with compiled classes.
     * @throws ImplerException when implementation cannot be generated.
     */
    private void createJar(Path temp, Path jarFile, Class<?> token) throws ImplerException {
        try (final JarOutputStream jarOutputStream = new JarOutputStream(Files.newOutputStream(jarFile), createManifest())) {
            final String pathFromTemp = token.getPackageName().replace('.', '/') + '/' + getImplClassName(token.getSimpleName()) + ".class";
            jarOutputStream.putNextEntry(new JarEntry(pathFromTemp));
            Files.copy(Path.of(temp.toString(), pathFromTemp), jarOutputStream);
        } catch (final IOException e) {
            throw new ImplerException("Unable to write implementation in the file");
        }
    }


    /**
     * Creates a manifest 1.0 for the JAR file.
     *
     * @return the manifest for the JAR file
     */
    private Manifest createManifest() {
        Manifest manifest = new Manifest();
        Attributes attr = manifest.getMainAttributes();
        attr.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        return manifest;
    }

    /**
     * Deletes a temp directory with implemeted file.
     *
     * @param dir the directory to delete
     * @return true if the directory was deleted successfully, false otherwise
     */
    private boolean deleteDirectory(final File dir) {
        final File[] list = dir.listFiles();
        if (list != null) {
            for (final File file : list) {
                deleteDirectory(file);
            }
        }
        return dir.delete();
    }

}
