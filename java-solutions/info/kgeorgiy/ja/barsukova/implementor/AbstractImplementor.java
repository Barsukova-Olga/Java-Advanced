package info.kgeorgiy.ja.barsukova.implementor;

import info.kgeorgiy.java.advanced.implementor.ImplerException;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class AbstractImplementor {
    private static final String LINE_SEPARATOR = System.lineSeparator();
 //   private static final String TAB = "\t";
    protected static final String CLOSING_BRACKET = "}";


    protected String getMethodImpl(Method method) {
        StringBuilder stringBuilder = new StringBuilder();
        String signature = getMethodSignature(method);
        stringBuilder.append(signature);
        stringBuilder.append(getMethodBody(method));
        stringBuilder.append(CLOSING_BRACKET);
        stringBuilder.append(LINE_SEPARATOR);
        return stringBuilder.toString();
    }


    protected String getMethodParameters(Method method) {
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

    protected String getMethodParameter(String parameterClassCanonicalName, String parameterName) {
        return parameterClassCanonicalName + " " + parameterName;
    }

    protected Path getImplClassPath(Path root, Path packages, String className) {
        return root.resolve(packages).resolve(getImplClassName(className) + ".java");
    }

    protected String getImplClassName(String className) {
        return className + "Impl";
    }

    protected String getClassPackage(String packageName) {
        String packageStatement = """
                package %s;
                """;
        return String.format(
                packageStatement,
                packageName
        );
    }

    protected void createOutputDirectory(Path javaSourcePath) throws ImplerException {
        try {
            Files.createDirectories(javaSourcePath.getParent());
        } catch (IOException e) {
            throw new ImplerException("Can't create path output directory");
        }

    }

    protected String getMethodBody(Method method) {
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

    protected abstract String getClassSignature(String className, String interfaceCanonicalName);

    protected abstract String getMethodSignature(Method method);
}
