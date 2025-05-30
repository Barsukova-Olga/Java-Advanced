package info.kgeorgiy.ja.barsukova.bank;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class LocalPerson implements Person{
    private final String name;
    private final String surname;
    private final String passportID;
    private final Map<String, Account> accounts;


    public LocalPerson(final String name, final String surname, final String passportID, final Map<String, Account> accounts) {
        this.name = name;
        this.surname = surname;
        this.passportID = passportID;
        this.accounts = accounts != null
                ? new ConcurrentHashMap<>(accounts)
                : new ConcurrentHashMap<>();
    }


    @Override
    public String getName() throws RemoteException {
        return name;
    }

    @Override
    public String getSurName() throws RemoteException {
        return surname;
    }

    @Override
    public String getPassportID() throws RemoteException {
        return passportID;
    }

    @Override
    public Map<String, Account> getAccounts() throws RemoteException {
        return Collections.unmodifiableMap(accounts);
    }

    @Override
    public Account getAccount(String subID) throws RemoteException {
        final Account account = new LocalAccount(subID);
        Account acc = accounts.putIfAbsent(subID, account);
        return Objects.requireNonNullElseGet(acc, () -> new LocalAccount(subID));
    }

    @Override
    public synchronized Account createAccount(final String subID) {
        return accounts.computeIfAbsent(subID, key -> new LocalAccount(String.format("%s:%s", passportID, subID), 0));

    }
}
