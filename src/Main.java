import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Version sans synchronisation ===");
        Compteur compteur1 = new Compteur();
        try {
            FileWriter writer1 = new FileWriter("resultat_sans_sync.csv");
            List<Thread> threads1 = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                Thread thread = new Thread(() -> {
                    for (int j = 0; j < 10000; j++) {
                        compteur1.incrementer(writer1);
                    }
                }, "Thread-" + (i + 1));
                threads1.add(thread);
            }
            for (Thread thread : threads1) {
                thread.start();
            }
            for (Thread thread : threads1) {
                thread.join();
            }
            System.out.println("Valeur finale: " + compteur1.value);
            writer1.close();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n=== Version avec synchronized ===");
        CompteurSync compteur2 = new CompteurSync();
        try {
            FileWriter writer2 = new FileWriter("resultat_avec_sync.csv");
            List<Thread> threads2 = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                Thread thread = new Thread(() -> {
                    for (int j = 0; j < 10000; j++) {
                        compteur2.incrementer(writer2);
                    }
                }, "Thread-" + (i + 1));
                threads2.add(thread);
            }
            for (Thread thread : threads2) {
                thread.start();
            }
            for (Thread thread : threads2) {
                thread.join();
            }
            System.out.println("Valeur finale: " + compteur2.value);
            writer2.close();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n=== Version avec ReentrantLock ===");
        CompteurAvecLock compteur3 = new CompteurAvecLock();
        try {
            FileWriter writer3 = new FileWriter("resultat_avec_lock.csv");
            List<Thread> threads3 = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                Thread thread = new Thread(() -> {
                    for (int j = 0; j < 10000; j++) {
                        compteur3.incrementer(writer3);
                    }
                }, "Thread-" + (i + 1));
                threads3.add(thread);
            }
            for (Thread thread : threads3) {
                thread.start();
            }
            for (Thread thread : threads3) {
                thread.join();
            }
            System.out.println("Valeur finale: " + compteur3.value);
            writer3.close();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n=== Test tryLock avec timeout ===");
        CompteurAvecLock compteur4 = new CompteurAvecLock();
        try {
            FileWriter writer4 = new FileWriter("resultat_trylock.csv");
            Thread threadTimeout = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    boolean success = compteur4.incrementerAvecTimeout(writer4, 100);
                    if (!success) {
                        System.out.println("Timeout sur l'incrément " + j);
                    }
                }
            }, "Thread-Timeout");
            threadTimeout.start();
            threadTimeout.join();
            writer4.close();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n=== Test lockInterruptibly ===");
        CompteurAvecLock compteur5 = new CompteurAvecLock();
        try {
            FileWriter writer5 = new FileWriter("resultat_interruptible.csv");
            Thread threadInterrupt = new Thread(() -> {
                try {
                    for (int j = 0; j < 100; j++) {
                        compteur5.incrementerInterruptible(writer5);
                        if (j == 50) {
                            Thread.currentThread().interrupt();
                        }
                    }
                } catch (InterruptedException e) {
                    System.out.println("Thread interrompu pendant lockInterruptibly");
                }
            }, "Thread-Interrupt");
            threadInterrupt.start();
            threadInterrupt.join();
            writer5.close();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }}
// ====== ETAPE 4 : Analyse Comparative ======
/*
| Critère d’Analyse                | Sans Synchronisation | Avec synchronized | Avec ReentrantLock |
|---------------------------------|----------------------|-------------------|--------------------|
| Valeur finale de value          | Incorrecte           | Correcte          | Correcte           |
| Temps d’exécution (ms)          | Faible               | Moyen             | Moyen              |
| Nombre de lignes dans le fichier| < 50000              | 50000             | 50000              |
| Valeurs dupliquées              | Oui                  | Non               | Non                |
| Valeurs manquantes              | Oui                  | Non               | Non                |
| Ordre des valeurs               | Désordonné           | Ordonné           | Ordonné            |
| Facilité d’implémentation       | Très facile          | Facile            | Difficile          |
| Performance                     | Excellente           | Moyenne           | Bonne              |
| Gestion des erreurs             | Faible               | Moyenne           | Bonne              |

Sans synchronisation : valeur incorrecte, fichier incohérent.
Avec synchronized : correct mais plus lent.
Avec ReentrantLock : plus flexible, même résultat.
Recommandation : synchronized pour simplicité.
Amélioration : BufferedWriter ou AtomicInteger pour performance.
*/