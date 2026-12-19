/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package contactdirectoryopt;


import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;


public class ContactDirectoryOpt {

    private static final String TITLE = "Contact Directory";

   
    static class Contact {

        private String name;
        private String phone;

        public Contact(String name, String phone) {
            this.name = name;
            this.phone = phone;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }

  
    static class ContactManager {

        private static final String FILE_NAME = "contacts.txt";
        private static final String SEPARATOR = "\t"; 

        private final ArrayList<Contact> contacts = new ArrayList<>();

        public ContactManager() {
            loadFromFile();
        }

        
        public String validate(String name, String phone) {
            if (name.isEmpty() && phone.isEmpty()) {
                return "Name and phone number must not be empty.";
            }
            if (name.isEmpty()) {
                return "Name must not be empty.";
            }
            if (phone.isEmpty()) {
                return "Phone number must not be empty.";
            }
            if (!phone.matches("\\d+")) {
                return "Phone number must contain digits only (0-9).";
            }
            if (phone.length() < 7 || phone.length() > 15) {
                return "Phone number must be 7 to 15 digits long.";
            }
            return null;
        }

        
        public String checkDuplicate(String name, String phone, Contact ignore) {
            for (Contact c : contacts) {
                if (c == ignore) {
                    continue; 
                }
                if (c.getName().equalsIgnoreCase(name)) {
                    return "A contact named \"" + c.getName() + "\" already exists.";
                }
                if (c.getPhone().equals(phone)) {
                    return "The number " + phone + " already belongs to \"" + c.getName() + "\".";
                }
            }
            return null;
        }

        
        public String addContact(String name, String phone) {
            name = name.trim();
            phone = phone.trim();
            String error = validate(name, phone);
            if (error == null) {
                error = checkDuplicate(name, phone, null);
            }
            if (error != null) {
                return error;
            }
            contacts.add(new Contact(name, phone));
            sortContacts();
            saveToFile();
            return null;
        }

        
        public String updateContact(Contact target, String name, String phone) {
            name = name.trim();
            phone = phone.trim();
            String error = validate(name, phone);
            if (error == null) {
                error = checkDuplicate(name, phone, target);
            }
            if (error != null) {
                return error;
            }
            target.setName(name);
            target.setPhone(phone);
            sortContacts();
            saveToFile();
            return null;
        }

        
        public void deleteContact(Contact target) {
            contacts.remove(target);
            saveToFile();
        }

        
        public ArrayList<Contact> search(String keyword) {
            keyword = keyword.trim().toLowerCase();
            ArrayList<Contact> results = new ArrayList<>();
            for (Contact c : contacts) {
                if (keyword.isEmpty() || c.getName().toLowerCase().contains(keyword)) {
                    results.add(c);
                }
            }
            return results;
        }

        
        public int getCount() {
            return contacts.size();
        }

       
        private void sortContacts() {
            Collections.sort(contacts, new Comparator<Contact>() {
                @Override
                public int compare(Contact a, Contact b) {
                    return a.getName().compareToIgnoreCase(b.getName());
                }
            });
        }

        
        private void saveToFile() {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
                for (Contact c : contacts) {
                    writer.write(c.getName() + SEPARATOR + c.getPhone());
                    writer.newLine();
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not save contacts to file:\n" + e.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void loadFromFile() {
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                contacts.add(new Contact("Bianne Jade", "09171234567"));
                contacts.add(new Contact("James Xander", "09281234567"));
                contacts.add(new Contact("Mark Earl", "09391234567"));
                contacts.add(new Contact("Jane Deonne", "09205392279"));
                sortContacts();
                saveToFile();
                return;
            }
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(SEPARATOR);
                    if (parts.length == 2 && !parts[0].trim().isEmpty() && !parts[1].trim().isEmpty()) {
                        contacts.add(new Contact(parts[0].trim(), parts[1].trim()));
                    }
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not read contacts file:\n" + e.getMessage(),
                        "Load Error", JOptionPane.ERROR_MESSAGE);
            }
            sortContacts();
        }
    }

   
    private static final ContactManager manager = new ContactManager();

    public static void main(String[] args) {
        String[] menu = {"Add", "List / Search", "Edit", "Delete", "Exit"};
        boolean running = true;

        while (running) {
            int choice = JOptionPane.showOptionDialog(null,
                    "Total contacts: " + manager.getCount() + "\n\nWhat would you like to do?",
                    TITLE, JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, menu, menu[0]);

            switch (choice) {
                case 0:
                    addContact();
                    break;
                case 1:
                    listContacts();
                    break;
                case 2:
                    editContact();
                    break;
                case 3:
                    deleteContact();
                    break;
                default: 
                    running = !confirmExit();
                    break;
            }
        }
    }

    
    private static void addContact() {
        String name = "";
        String phone = "";
        while (true) {
            name = askText("Enter the contact's NAME:", "Add Contact", name);
            if (name == null) {
                return; 
            }
            phone = askText("Enter the PHONE NUMBER (digits only):", "Add Contact", phone);
            if (phone == null) {
                return;
            }
            String error = manager.addContact(name, phone);
            if (error == null) {
                JOptionPane.showMessageDialog(null, "Contact added successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            showError(error); 
        }
    }

    
    private static void listContacts() {
        String keyword = askText("Search by name (leave blank to show all):", "List / Search", "");
        if (keyword == null) {
            return;
        }
        ArrayList<Contact> results = manager.search(keyword);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No contacts found.",
                    "List / Search", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder text = new StringBuilder();
        text.append(String.format("%-4s %-28s %s%n", "#", "NAME", "PHONE"));
        text.append("--------------------------------------------------\n");
        int number = 1;
        for (Contact c : results) {
            text.append(String.format("%-4d %-28s %s%n", number++, c.getName(), c.getPhone()));
        }
        text.append("\nShowing " + results.size() + " of " + manager.getCount() + " contacts");

   
        JTextArea area = new JTextArea(text.toString(), 14, 42);
        area.setEditable(false);
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        JOptionPane.showMessageDialog(null, new JScrollPane(area),
                "Contact List", JOptionPane.PLAIN_MESSAGE);
    }

   
    private static void editContact() {
        Contact target = pickContact("edit");
        if (target == null) {
            return;
        }
        String name = target.getName();
        String phone = target.getPhone();
        while (true) {
            name = askText("Edit the NAME:", "Edit Contact", name);
            if (name == null) {
                return;
            }
            phone = askText("Edit the PHONE NUMBER (digits only):", "Edit Contact", phone);
            if (phone == null) {
                return;
            }
            String error = manager.updateContact(target, name, phone);
            if (error == null) {
                JOptionPane.showMessageDialog(null, "Contact updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            showError(error);
        }
    }

    
    private static void deleteContact() {
        Contact target = pickContact("delete");
        if (target == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(null,
                "Delete \"" + target.getName() + "\" (" + target.getPhone() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            manager.deleteContact(target);
            JOptionPane.showMessageDialog(null, "Contact deleted.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static boolean confirmExit() {
        int choice = JOptionPane.showConfirmDialog(null,
                "Are you sure you want to exit?\n(Your contacts are already saved.)",
                "Exit", JOptionPane.YES_NO_OPTION);
        return choice == JOptionPane.YES_OPTION;
    }

   
    private static Contact pickContact(String action) {
        if (manager.getCount() == 0) {
            JOptionPane.showMessageDialog(null, "There are no contacts yet.",
                    TITLE, JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        String keyword = askText("Search for the contact to " + action
                + " (leave blank to show all):", "Select Contact", "");
        if (keyword == null) {
            return null;
        }
        ArrayList<Contact> matches = manager.search(keyword);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No contacts found.",
                    "Select Contact", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }

        String[] options = new String[matches.size()];
        for (int i = 0; i < matches.size(); i++) {
            options[i] = matches.get(i).getName() + "  -  " + matches.get(i).getPhone();
        }
        Object chosen = JOptionPane.showInputDialog(null,
                "Select the contact to " + action + ":", "Select Contact",
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (chosen == null) {
            return null;
        }
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(chosen)) {
                return matches.get(i);
            }
        }
        return null;
    }

    
    private static String askText(String message, String title, String startValue) {
        Object result = JOptionPane.showInputDialog(null, message, title,
                JOptionPane.QUESTION_MESSAGE, null, null, startValue);
        return result == null ? null : result.toString();
    }

    private static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Invalid Input", JOptionPane.WARNING_MESSAGE);
    }
}
