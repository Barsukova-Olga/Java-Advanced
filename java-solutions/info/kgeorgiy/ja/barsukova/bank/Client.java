package info.kgeorgiy.ja.barsukova.bank;

import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;

import static org.junit.Assert.assertNotNull;


public final class Client {


    private Client() {
    }

    public static void main(final String... args) throws RemoteException {

        if (args.length != 5) {
            throw new IllegalArgumentException("Count arguments must be 5");
        }
        for (String arg : args) {
            if (arg == null) {
                throw new IllegalArgumentException("All arguments must be non-null");
            }
        }

        final String name = args[0];
        final String surName = args[1];
        final String passportID = args[2];
        final String accountId = args[3];
        final int different;
        try {
            different = Integer.parseInt(args[4]);
        } catch (final NumberFormatException e) {
            System.err.println("different can't parse to int" + e.getMessage());
            return;
        }


        final Bank bank;
        try {
            bank = (Bank) Naming.lookup("//localhost/bank");
        } catch (final NotBoundException e) {
            System.out.println("Bank is not bound");
            return;
        } catch (final MalformedURLException e) {
            System.out.println("Bank URL is invalid");
            return;
        }

        for (int i = 0; i < 5; ++i) {
            final String id = Integer.toString(i);
            assertNotNull(bank.createPerson("Name_" + id, "Surname_" + id, id));
        }

        Person person;
        try {
            person = bank.createPerson(name, surName, passportID);
        } catch (IllegalArgumentException e) {
            System.out.print("Person already exist");
        }

        Account account = bank.getAccount(passportID + ":" + accountId, false);

        System.out.println("Account id: " + account.getId());
        System.out.println("Money: " + account.getAmount());
        System.out.println("Adding money");
        account.changeAmount(different);
        System.out.println("Money: " + account.getAmount());
    }
}
