WindowsDockerSandbox[NATIVE]: Exec compile
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:4: error: package org.junit does not exist
import org.junit.AfterClass;
^
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:5: error: package org.junit does not exist
import org.junit.BeforeClass;
^
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:6: error: package org.junit does not exist
import org.junit.Test;
^
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:16: error: package org.junit does not exist
import static org.junit.Assert.*;
^
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\Client.java:8: error: package org.junit does not exist
import static org.junit.Assert.assertNotNull;
^
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\Client.java:8: error: static import only from classes and interfaces
import static org.junit.Assert.assertNotNull;
^
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:26: error: cannot find symbol
@BeforeClass
^
symbol:   class BeforeClass
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:39: error: cannot find symbol
@AfterClass
^
symbol:   class AfterClass
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:55: error: cannot find symbol
@Test
^
symbol:   class Test
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:69: error: cannot find symbol
@Test
^
symbol:   class Test
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:94: error: cannot find symbol
@Test
^
symbol:   class Test
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:121: error: cannot find symbol
@Test
^
symbol:   class Test
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:128: error: cannot find symbol
@Test
^
symbol:   class Test
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:35: error: cannot find symbol
assertNotNull(bank.createPerson("Name_" + id, "Surname_" + id, id));
^
symbol:   method assertNotNull(Person)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:45: error: cannot find symbol
assertEquals(a.getName(), b.getName());
^
symbol:   method assertEquals(String,String)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:46: error: cannot find symbol
assertEquals(a.getSurName(), b.getSurName());
^
symbol:   method assertEquals(String,String)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:47: error: cannot find symbol
assertEquals(a.getPassportID(), b.getPassportID());
^
symbol:   method assertEquals(String,String)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:51: error: cannot find symbol
assertEquals(expected.getId(), actual.getId());
^
symbol:   method assertEquals(String,String)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:52: error: cannot find symbol
assertEquals(expected.getAmount(), actual.getAmount());
^
symbol:   method assertEquals(int,int)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:61: error: cannot find symbol
assertEquals("Name_" + id, remotePerson.getName());
^
symbol:   method assertEquals(String,String)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:62: error: cannot find symbol
assertEquals("Surname_" + id, remotePerson.getSurName());
^
symbol:   method assertEquals(String,String)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:63: error: cannot find symbol
assertEquals(id, remotePerson.getPassportID());
^
symbol:   method assertEquals(String,String)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:76: error: cannot find symbol
assertNotNull(remotePerson.createAccount(Integer.toString(j)));
^
symbol:   method assertNotNull(Account)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:80: error: cannot find symbol
assertNotNull(bank.createAccount(String.format("%s:%s", passport, Integer.toString(j)), false));
^
symbol:   method assertNotNull(Account)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:107: error: cannot find symbol
assertEquals(0, localAccount.getAmount());
^
symbol:   method assertEquals(int,int)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:112: error: cannot find symbol
assertEquals(200, localAccount.getAmount());
^
symbol:   method assertEquals(int,int)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:124: error: cannot find symbol
assertThrows(IllegalArgumentException.class, () ->
^
symbol:   method assertThrows(Class<IllegalArgumentException>,()->bank.c[...]234"))
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\BankTest.java:150: error: cannot find symbol
assertEquals(account.getAmount(), amount + 50 * threads);
^
symbol:   method assertEquals(int,int)
location: class BankTest
\mnt\repo\java-solutions\info\kgeorgiy\ja\barsukova\bank\Client.java:54: error: cannot find symbol
assertNotNull(bank.createPerson("Name_" + id, "Surname_" + id, id));
^
symbol:   method assertNotNull(Person)
location: class Client
29 errors
