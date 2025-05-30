package info.kgeorgiy.ja.barsukova.bank;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Bank extends Remote {
    /**
     * Creates a new account with specified identifier if it does not already exist.
     * @param id account id
     * @return created or existing account.
     */
    Account createAccount(String id, boolean local) throws RemoteException;

    /**
     * Returns account by identifier.
     * @param id account id
     * @return account with specified identifier or {@code null} if such account does not exist.
     */
    Account getAccount(String id, boolean local) throws RemoteException;

    Person getPerson(String id, boolean local) throws RemoteException;

    Person createPerson(final String name, final String surname, final String passportID) throws RemoteException;
}
