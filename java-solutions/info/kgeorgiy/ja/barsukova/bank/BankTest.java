package info.kgeorgiy.ja.barsukova.bank;


import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.*;



import static org.junit.Assert.*;


public class BankTest {
    private static Bank bank;

    private static final int PORT = 1234;
    private static final String BANK_ID = "BankTest";


    @BeforeClass
    public static void startTest() throws Exception {
        Registry registry = LocateRegistry.createRegistry(PORT);
        bank = new RemoteBank(PORT);
        UnicastRemoteObject.exportObject(bank, PORT);
        registry.rebind(BANK_ID, bank);

        for (int i = 0; i < 5; ++i) {
            final String id = Integer.toString(i);
            assertNotNull(bank.createPerson("Name_" + id, "Surname_" + id, id));
        }
    }

    @AfterClass
    public static void cleanup() throws Exception {
        LocateRegistry.getRegistry(PORT).unbind(BANK_ID);
    }

    private static void equalsPersons(final Person a, final Person b) throws RemoteException {
        assertEquals(a.getName(), b.getName());
        assertEquals(a.getSurName(), b.getSurName());
        assertEquals(a.getPassportID(), b.getPassportID());
    }

    private static void equalsAccounts(final Account expected, final Account actual) throws RemoteException {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getAmount(), actual.getAmount());
    }

    @Test
    public void test_1_createPersons() throws RemoteException {
        for (int i = 0; i < 5; ++i) {
            final String id = Integer.toString(i);

            final Person remotePerson = bank.getPerson(id, false);
            assertEquals("Name_" + id, remotePerson.getName());
            assertEquals("Surname_" + id, remotePerson.getSurName());
            assertEquals(id, remotePerson.getPassportID());

            equalsPersons(remotePerson, bank.getPerson(id, true));
        }
    }

    @Test
    public void test_2_1_createAccounts() throws RemoteException {
        for (int i = 0; i < 5; ++i) {
            final String passport = Integer.toString(i);
            final Person remotePerson = bank.getPerson(passport, false);

            for (int j = 0; j < 5 / 2; j++) {
                assertNotNull(remotePerson.createAccount(Integer.toString(j)));
            }

            for (int j = 5 / 2; j < 5; j++) {
                assertNotNull(bank.createAccount(String.format("%s:%s", passport, Integer.toString(j)), false));
            }
        }
        for (int i = 0; i < 5; ++i) {
            final String passport = Integer.toString(i);
            final Person remotePerson = bank.getPerson(passport, false);

            for (int j = 0; j < 5 ; j++) {
                equalsAccounts(remotePerson.getAccount(Integer.toString(j)), bank.getAccount(String.format("%s:%s", passport, Integer.toString(j)), false));
            }

        }
    }

    @Test
    public void test_2_23_changesRemoteVsLocal() throws RemoteException {
        String passportId = "RvsL";
        String accountId = "RvsL";

        Person remotePerson = bank.createPerson("RvsL", "RvsL", passportId);
        Account remoteAccount = remotePerson.getAccount(accountId);

        Person localPerson = bank.getPerson(passportId, true);
        Account localAccount = localPerson.getAccount(accountId);

        remoteAccount.setAmount(200);

        assertEquals(0, localAccount.getAmount());

        localPerson = bank.getPerson(passportId, true);
        localAccount = localPerson.getAccount(accountId);

        assertEquals(200, localAccount.getAmount());

        remotePerson.createAccount("New_R").changeAmount(300);

        localPerson = bank.getPerson(passportId, true);

        equalsAccounts(remotePerson.getAccount("New_R"), localPerson.getAccount("New_R"));
    }

    @Test
    public void test_3_2_samePersonIDCreating() throws RemoteException {
        bank.createPerson("First", "First", "1234");
        assertThrows(IllegalArgumentException.class, () ->
                bank.createPerson("Second", "Second", "1234"));
    }

    @Test
    public void test_4_multiChangeAccounThreading() throws RemoteException {
        final Person person = bank.createPerson("Multi", "Multi", "multi");
        final Account account = person.createAccount("multi");

        final int amount = account.getAmount();
        final int threads = 1000;
        final ExecutorService threadPool = Executors.newFixedThreadPool(threads);

      for (int i = 0 ; i < threads; i++ ) {
          threadPool.submit(() -> {
              try {
                  account.changeAmount(100);
                  account.changeAmount(-50);

                  Thread.sleep(ThreadLocalRandom.current().nextInt(10));
              } catch (RemoteException | InterruptedException e) {
                  throw new RuntimeException(e);
              }
          });
      }
      threadPool.shutdown();
      assertEquals(account.getAmount(), amount + 50 * threads);
    }

}