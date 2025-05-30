package info.kgeorgiy.ja.barsukova.bank;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;

public interface Person extends Remote, Serializable {
    String getName() throws RemoteException;
    String getSurName() throws RemoteException;
    String getPassportID() throws RemoteException;

    Map<String, Account> getAccounts() throws RemoteException;
    Account getAccount(String accountID) throws RemoteException;
    Account createAccount(String data) throws RemoteException;
}
