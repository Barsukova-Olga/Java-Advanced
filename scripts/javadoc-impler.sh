#!/bin/bash
package="info/kgeorgiy/ja/barsukova/implementor"
# NOTE: прилинковать ImplerException, Impler, JarImpler чтобы были кликабельны ссылки на ГКшные интерфейсы
javadoc -version -private -author -cp "../../java-advanced-2025/artifacts/*" "../java-solutions/$package/Implementor.java" -d "../javadoc"

