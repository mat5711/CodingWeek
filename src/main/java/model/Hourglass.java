package model;

import java.io.Serializable;
import java.util.Timer;
import java.util.TimerTask;

public class Hourglass implements Serializable {
    private static final long serialVersionUID = 5L;

    private long duration; // Durée du sablier en millisecondes
    private Timer timer;
    private boolean active;
    private long startTime;
    private long remainingTime;
    private TimerTask callback;

    private TimerTask tickingCallback;
    private int tickingInterval;
    private Timer tickingTimer;

    /**
     * Constructeur pour initialiser le sablier avec une durée donnée.
     *
     * @param durationInMilliSeconds La durée du sablier en millisecondes.
     */
    public Hourglass(long durationInMilliSeconds) {
        this.duration = durationInMilliSeconds;
        this.timer = new Timer();
        this.active = false;
        this.remainingTime = durationInMilliSeconds;

        this.tickingCallback = null;
        this.tickingInterval = 0;
        this.tickingTimer = new Timer();
    }

    /**
     * Permet de mettre une tâche à effectuer en parallèle pendant qu'il est actif
     */
    public void setTickingTask(TimerTask tickingCallback, int tickingInterval) {
        // if a ticking task is alreany running, obliterate it, if the main task is already running, directly start the ticking task
        stopTickingTask();

        // Set the new ticking task and interval
        this.tickingCallback = tickingCallback;
        this.tickingInterval = tickingInterval;

        // If the main task is already running, start the ticking task
        if (active && tickingCallback != null) {
            tickingTimer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    tickingCallback.run();
                }
            }, 0, tickingInterval);
        }
    }

    public void stopTickingTask() {
        //if (tickingCallback != null) {
        //    tickingCallback.cancel();
        //}
        if (tickingTimer != null) {
            tickingTimer.cancel();
            tickingTimer = new Timer();
        }
    }

    /**
     * Démarre le sablier avec un TimerTask qui sera appelé une fois que le
     * compte à rebours est terminé.
     *
     * @param callback La tâche à exécuter une fois que la durée est écoulée.
     */
    public void start(TimerTask callback) {
        //System.out.println("Hourglass.start : " + this);
        if (active) {
            //System.out.println("Le sablier est déjà actif !");
            return;
        }
        this.callback = callback;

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
        }, remainingTime);

        //System.out.println("Hourglass.start : tickingCallback = " + tickingCallback);
        // if present, run the ticking task if not already running
        if (tickingCallback != null) {
            tickingTimer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    tickingCallback.run();
                }
            }, 0, tickingInterval);
        }
    }

    public void stop() {
        if (active) {
            timer.cancel(); // Annule le timer
            stopTickingTask(); // Stop the ticking task
            active = false;
        }
    }

    public void pause() {
       // System.out.println("Hourglass.pause : " + this);
        if (active) {
            timer.cancel(); // Annule le timer
            stopTickingTask(); // Stop the ticking task
            active = false;
            long elapsedTime = System.currentTimeMillis() - startTime;
            remainingTime -= elapsedTime; // Met à jour le temps restant
          //  System.out.println("Hourglass.paused");
        }
    }

    public void resume() {
        // System.out.println("Hourglass.resume : " + this);
        // Continue la dernière tâche
        if (!active && remainingTime > 0) {
            timer = new Timer(); // Reinitialize the timer
            start(callback); // Redémarre le sablier avec le temps restant
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setDuration(long durationInMilliSeconds) {
        this.duration = durationInMilliSeconds;
        this.remainingTime = durationInMilliSeconds;
    }

    public long getDuration() {
        return duration;
    }

    public Timer getTimer() {
        return timer;
    }

    public int getRemainingTime() {
        if (!active) {
            return (int) (remainingTime / 1000); // Return remaining time in seconds
        }
        long elapsedTime = System.currentTimeMillis() - startTime;
        return (int) ((remainingTime - elapsedTime) / 1000); // Return remaining time in seconds
    }

    public void reset() {
        this.remainingTime = duration;
        this.active = false;
        this.startTime = 0;
        this.timer.cancel();
        this.timer = new Timer();

        // Stop any existing ticking task
        stopTickingTask();

        // If the main task is active, restart the ticking task
//        if (active && tickingCallback != null) {
//            tickingTimer.scheduleAtFixedRate(new TimerTask() {
//                @Override
//                public void run() {
//                    tickingCallback.run();
//                }
//            }, 0, tickingInterval);
//        }
    }
}