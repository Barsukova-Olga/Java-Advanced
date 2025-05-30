package info.kgeorgiy.ja.barsukova.bank;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Bank extends Remote {
    /**
     * Creates a new account with specified identifier if it does not already exist.
     * @param id account id
     * @param local flag is LOCAL acoount
     * @return created or existing account.
     */
    Account createAccount(String id, boolean local) throws RemoteException;

    /**
     * Returns account by identifier.
     * @param id account id
     * @param local flag is LOCAL acoount
     * @return account with specified identifier or make new accounr if such account does not exist.
     */
    Account getAccount(String id, boolean local) throws RemoteException;

    /**
     * Returns person by identifier.
     * @param id person id
     * @param local flag is LOCAL person
     * @return account with specified identifier or {@code null} if such person does not exist.
     */
    Person getPerson(String id, boolean local) throws RemoteException;

    /**
     * Creates a new Person with specified identifier if it does not already exist.
     * @param passportID person id
     * @param name person name
     * @param surname person name
     * @return account with specified identifier or {@code null} if such person does not exist.
     */
    Person createPerson(final String name, final String surname, final String passportID) throws RemoteException;
}
