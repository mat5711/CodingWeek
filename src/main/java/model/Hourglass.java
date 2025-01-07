package model;


import java.util.Timer;
import java.util.TimerTask;

public class Hourglass {
    private long duration; // Durée du sablier en millisecondes
    private Timer timer;
    private boolean active;
    private long startTime;


    /**
     * Constructeur pour initialiser le sablier avec une durée donnée.
     *
     * @param durationInMilliSeconds La durée du sablier en millisecondes.
     */
    public Hourglass(long durationInMilliSeconds) {
        this.duration = durationInMilliSeconds;
        this.timer = new Timer();
        this.active = false;
    }


    /**
     * Démarre le sablier avec un TimerTask qui sera appelé une fois que le
     * compte à rebours est terminé.
     *
     * @param callback La tâche à exécuter une fois que la durée est écoulée.
     */
    public void start(TimerTask callback) {
        if (active) {
            System.out.println("Le sablier est déjà actif !");
            return;
        }

        active = true;
        startTime = System.currentTimeMillis();

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                active = false; // Le sablier devient inactif une fois la durée écoulée
                if (callback != null) {
                    callback.run(); // Appel de la méthode de callback
                }
            }
        }, duration);
    }


    public void stop() {
        if (active) {
            timer.cancel(); // Annule le timer
            active = false;
        }
    }


    public void pause() {
        if (active) {
            timer.cancel(); // Annule le timer
            active = false;
            long elapsedTime = System.currentTimeMillis() - startTime;
            remainingTime -= elapsedTime; // Met à jour le temps restant
        }
    }

    public void resume(TimerTask callback) {
        if (!active && remainingTime > 0) {
            start(callback); // Redémarre le sablier avec le temps restant
        }
    }

    public boolean isActive() {return active;}


    public void setDuration(long durationInMilliSeconds) {this.duration = durationInMilliSeconds;}


    public long getDuration() {return duration;}

    public Timer getTimer() {
        return timer;
    }

    public int getRemainingTime() {
        if (!active) {
            return 0;
        }
        long elapsedTime = System.currentTimeMillis() - this.startTime;
        return (int) ((duration - elapsedTime) / 1000); // Return remaining time in seconds
    }
}
