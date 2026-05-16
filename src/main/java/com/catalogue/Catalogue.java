package com.catalogue;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class Catalogue {
    private ArrayList<Publication> publications = new ArrayList<>();

    public void addPublication(Publication p) {
        publications.add(p);
    }

    public void removePublicationByTitle(String title) throws BookNotFoundException {
        Publication found = findPublicationByTitle(title);
        if (found == null) throw new BookNotFoundException(title);
        publications.remove(found);
    }

    public Publication findPublicationByTitle(String title) {
        return publications.stream()
            .filter(p -> p.getTitle().equalsIgnoreCase(title))
            .findFirst().orElse(null);
    }

    public List<Publication> searchByTitle(String query) {
        return publications.stream()
            .filter(p -> p.getTitle().toLowerCase().contains(query.toLowerCase()))
            .collect(Collectors.toList());
    }

    public void updatePublication(String title, Book updated) throws BookNotFoundException {
        Publication existing = findPublicationByTitle(title);
        if (existing == null) throw new BookNotFoundException(title);
        publications.set(publications.indexOf(existing), updated);
    }

    public ArrayList<Publication> getAllPublications() {
        return publications;
    }

    public void saveToFile(String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(publications);
        }
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            publications = (ArrayList<Publication>) ois.readObject();
        }
    }
}