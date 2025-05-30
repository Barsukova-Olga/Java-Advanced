package info.kgeorgiy.ja.barsukova.bank;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;

public interface Person extends Remote, Serializable {
    /** Returns person name.*/
    String getName() throws RemoteException;

    /** Returns person surname.*/
    String getSurName() throws RemoteException;

    /** Returns person identifier. */
    String getPassportID() throws RemoteException;

    /** Returns person's map accounts. */
    Map<String, Account> getAccounts() throws RemoteException;

    /** Returns person's account by subID.
     * @param subID acoount id
     */
    Account getAccount(String subID) throws RemoteException;

    /** Create person's account by subID.
     * @param subID acoount id
     */
    Account createAccount(String subID) throws RemoteException;
}
