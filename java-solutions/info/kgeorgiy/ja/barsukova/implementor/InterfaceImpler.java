package info.kgeorgiy.ja.barsukova.implementor;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import info.kgeorgiy.java.advanced.implementor.Impler;

import info.kgeorgiy.java.advanced.implementor.ImplerException;

public class InterfaceImpler extends AbstractImplementor implements Impler {

    @Override
    public void implement(Class<?> token, Path root) throws ImplerException {
        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append(getClassPackage(token.getPackageName()));
        stringBuilder.append(getClassSignature(token.getSimpleName(), token.getCanonicalName()));

        Method[] methods = token.getMethods();
        for (Method method: methods) {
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
    }


    @Override
    protected String getMethodSignature(Method method) {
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


    @Override
    protected String getClassSignature(String className, String interfaceCanonicalName) {
        String signature = """
                public class %s implements %s {
                """;
        return String.format(signature, getImplClassName(className), interfaceCanonicalName);
    }
}
