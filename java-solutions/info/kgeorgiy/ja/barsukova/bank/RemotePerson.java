package info.kgeorgiy.ja.barsukova.bank;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RemotePerson implements Person{
    private int port;
    private final String name;
    private final String surname;
    private final String passportID;
    private final Map<String, Account> accounts;


    public RemotePerson(final String name, final String surname, final String passportID, final Map<String, Account> accounts, int port) {
        this.port = port;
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
    public synchronized Account getAccount(String subID) throws RemoteException {
        if (subID == null) {
            throw new IllegalArgumentException("Invalid account ID format");
        }

        final Account acc = accounts.get(subID);
        if (acc != null) {
            return acc;
        }
        RemoteAccount newAccount = new RemoteAccount(subID);
        Account account = accounts.putIfAbsent(subID, newAccount);

        if (account == null) {
            try {
                UnicastRemoteObject.exportObject(newAccount, port);
                return newAccount;
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }
        return account;
    }

    @Override
    public synchronized Account createAccount(final String subID) throws RemoteException {
        final Account account = new RemoteAccount(subID);
        Account acc = accounts.putIfAbsent(subID, account);
        if (acc == null) {
            UnicastRemoteObject.exportObject(account, port);
            return account;
        } else {
            return acc;
        }

    }
}
