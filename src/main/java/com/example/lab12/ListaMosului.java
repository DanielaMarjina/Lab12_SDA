package com.example.lab12;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class ListaMosului {
    private Map<String, List<Student>> mapNume = new TreeMap<>();
    private Map<Double, List<Student>> mapMedie = new TreeMap<>();
    private Map<String, List<Student>> mapLocalitate = new TreeMap<>();

    public ListaMosului(File f) throws FileNotFoundException {
        Scanner sc=new Scanner(f);
        List<Student> lstud=new ArrayList<>();
        while(sc.hasNextLine()){
            String linie=sc.nextLine();
            if (linie.isEmpty())
                continue;
            String parts[]=linie.split(",");
            String nume=parts[0];
            Double medie=Double.parseDouble(parts[1]);
            String localitate=parts[2];
            Student student=new Student(nume,medie,localitate);
            lstud.add(student);
        }
        for (Student s : lstud) {
            inscrieInListaMosului(s);
        }
        sc.close();

    }

    public ListaMosului() {
        for (Student s : exempluDeTest()) {
            inscrieInListaMosului(s);
        }
    }

    public void inscrieInListaMosului(Student s) {
        mapNume.computeIfAbsent(s.getNume(), k -> new ArrayList<>()).add(s);
        mapMedie.computeIfAbsent(s.getMedie(), k -> new ArrayList<>()).add(s);
        mapLocalitate.computeIfAbsent(s.getLocalitate(),
                k -> new ArrayList<>()).add(s);
    }

    //
// map.computeIfAbsent(cheie,k -> new ArrayList<>()).add(val) este
// echivalent cu secventa:
// List<E> lst = map.get(cheie);
// if (lst == null) {
// lst = new ArrayList<>();
// map.put(cheie, lst);
// }
// lst.add(val);
    private List<Student> exempluDeTest() {
        Student[] lstStud = new Student[]{new Student("Ionel", 6.55, "Suceava"),
                new Student("Viorel", 7.45, "Suceava"),
                new Student("Violeta", 6.55, "Radauti"),
                new Student("Elena", 8.25, "Cajvana"),
                new Student("Mariana", 9.75, "Suceava"),
                new Student("Costel", 6.55, "Radauti"),
                new Student("Ionel", 8.25, "Cajvana"),
                new Student("Violeta", 8.55, "Campulung Moldovenesc"),
                new Student("Ioana", 8.35, "Vatra-Dornei")};
        return Arrays.asList(lstStud);
    }

    public Map<String, List<Student>> getMapNume() {
        return mapNume;
    }

    public Map<Double, List<Student>> getMapMedie() {
        return mapMedie;
    }

    public Map<String, List<Student>> getMapLocalitate() {
        return mapLocalitate;
    }
}