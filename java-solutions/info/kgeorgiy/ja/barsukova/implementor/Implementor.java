package info.kgeorgiy.ja.barsukova.implementor;

import java.lang.reflect.Modifier;
import java.nio.file.Path;
import info.kgeorgiy.java.advanced.implementor.Impler;
import info.kgeorgiy.java.advanced.implementor.ImplerException;


public class Implementor implements Impler {
    private final Impler interfaceImpler;
    private final Impler abstarctClassImpler;

    public Implementor() {
        this.interfaceImpler = new InterfaceImpler();
        this.abstarctClassImpler = new AbstractClassImpler();
    }

    @Override
    public void implement(Class<?> token, Path root) throws ImplerException {
        if(token.isPrimitive()) {
            throw new ImplerException("Primitive can't be implemented");
        }
//        if (Modifier.isFinal(token.getModifiers())) {
//            throw new ImplerException("Final class can't be implemented");
//        }

        if(Modifier.isPrivate(token.getModifiers())) {
            throw new ImplerException("Private class can't be implemented");
        }
        if (token.isInterface()) {
            interfaceImpler.implement(token, root);
        } else if (Modifier.isAbstract(token.getModifiers())) {
            abstarctClassImpler.implement(token, root);
        } else {
            throw new ImplerException("Unexpected construction");
        }
    }

}
