import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

class Compteur {
    public int value = 0;

    public void incrementer(FileWriter writer) {
        value++;
        try {
            writer.write(Thread.currentThread().getName() + " ; " + value + "\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class CompteurSync {
    public int value = 0;

    public synchronized void incrementer(FileWriter writer) {
        value++;
        try {
            writer.write(Thread.currentThread().getName() + " ; " + value + "\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class CompteurAvecLock {
    public int value = 0;
    private final ReentrantLock lock = new ReentrantLock();

    public void incrementer(FileWriter writer) {
        lock.lock();
        try {
            value++;
            writer.write(Thread.currentThread().getName() + " ; " + value + "\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            lock.unlock();
        }
    }

    public boolean incrementerAvecTimeout(FileWriter writer, long timeout) {
        try {
            if (lock.tryLock(timeout, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                try {
                    value++;
                    writer.write(Thread.currentThread().getName() + " ; " + value + "\n");
                    writer.flush();
                    return true;
                } finally {
                    lock.unlock();
                }
            }
            return false;
        } catch (InterruptedException | IOException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public void incrementerInterruptible(FileWriter writer) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            value++;
            writer.write(Thread.currentThread().getName() + " ; " + value + "\n");
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}

