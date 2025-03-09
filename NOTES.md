ERROR: Test EasyLambdaTest.test03_naryTreeSpliterator() failed: >>> EasyLambdaTest Easy for info.kgeorgiy.ja.barsukova.lambda.Lambda / === test03_naryTreeSpliterator() / .forEachRemaining() / org.opentest4j.AssertionFailedError: getExactSizeIfKnown() ==> expected: <1> but was: <-1>

    info.kgeorgiy.java.advanced.base.ContextException: >>> EasyLambdaTest Easy for info.kgeorgiy.ja.barsukova.lambda.Lambda / === test03_naryTreeSpliterator() / .forEachRemaining() / org.opentest4j.AssertionFailedError: getExactSizeIfKnown() ==> expected: <1> but was: <-1>
        at info.kgeorgiy.java.advanced.base/info.kgeorgiy.java.advanced.base.Context.context(Context.java:64)
        at info.kgeorgiy.java.advanced.base/info.kgeorgiy.java.advanced.base.Context.context(Context.java:46)
        at info.kgeorgiy.java.advanced.lambda/info.kgeorgiy.java.advanced.lambda.LambdaTest.lambda$testSpliterator$6(LambdaTest.java:61)
        at java.base/java.util.Spliterators$ArraySpliterator.forEachRemaining(Spliterators.java:1024)
        at java.base/java.util.stream.Streams$ConcatSpliterator.forEachRemaining(Streams.java:734)
        at java.base/java.util.stream.ReferencePipeline$Head.forEachOrdered(ReferencePipeline.java:772)
        at info.kgeorgiy.java.advanced.lambda/info.kgeorgiy.java.advanced.lambda.LambdaTest.testSpliterator(LambdaTest.java:61)
        at info.kgeorgiy.java.advanced.lambda/info.kgeorgiy.java.advanced.lambda.EasyLambdaTest.test03_naryTreeSpliterator(EasyLambdaTest.java:40)   
        at java.base/java.lang.reflect.Method.invoke(Method.java:580)
        at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
        at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
    Caused by: org.opentest4j.AssertionFailedError: getExactSizeIfKnown() ==> expected: <1> but was: <-1>
        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.AssertionFailureBuilder.build(AssertionFailureBuilder.java:151)
        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.AssertionFailureBuilder.buildAndThrow(AssertionFailureBuilder.java:132)
        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.AssertEquals.failNotEqual(AssertEquals.java:197)
        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.AssertEquals.assertEquals(AssertEquals.java:182)
        at org.junit.jupiter.api@5.10.2/org.junit.jupiter.api.Assertions.assertEquals(Assertions.java:680)
        at info.kgeorgiy.java.advanced.lambda/info.kgeorgiy.java.advanced.lambda.LambdaTest.lambda$checker$9(LambdaTest.java:159)
        at info.kgeorgiy.java.advanced.lambda/info.kgeorgiy.java.advanced.lambda.LambdaTest$TestSpliterator.spliterator(LambdaTest.java:131)
        at info.kgeorgiy.java.advanced.lambda/info.kgeorgiy.java.advanced.lambda.LambdaTest$TestSpliterator.lambda$checker$0(LambdaTest.java:124)    
        at java.base/java.lang.Iterable.forEach(Iterable.java:75)
        at info.kgeorgiy.java.advanced.lambda/info.kgeorgiy.java.advanced.lambda.LambdaTest.lambda$testSpliterator$5(LambdaTest.java:61)
        at info.kgeorgiy.java.advanced.base/info.kgeorgiy.java.advanced.base.SupplierE.lambda$of$0(SupplierE.java:13)
        at info.kgeorgiy.java.advanced.base/info.kgeorgiy.java.advanced.base.Context.context(Context.java:60)
        ... 10 more
ERROR: Tests: failed
