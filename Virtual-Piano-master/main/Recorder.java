package main;

import java.util.ArrayList;
import java.util.List;

public class Recorder {
    
    private List<Integer> currentRecording;
    private List<List<Integer>> savedMelodies;
    private boolean isRecording;
    private Thread playThread;
    private boolean stopPlaybackFlag;
    
    public Recorder() {
        currentRecording = new ArrayList<>();
        savedMelodies = new ArrayList<>();
        isRecording = false;
        playThread = null;
        stopPlaybackFlag = false;
    }
    
    public void startRecording() {
        currentRecording.clear();
        isRecording = true;
        System.out.println("=== ЗАПИСЬ НАЧАЛАСЬ ===");
    }
    
    public void stopRecording() {
        isRecording = false;
        if (!currentRecording.isEmpty()) {
            savedMelodies.add(new ArrayList<>(currentRecording));
            System.out.println("=== СОХРАНЕНО МЕЛОДИЙ: " + savedMelodies.size() + " ===");
        }
        System.out.println("=== ЗАПИСЬ ЗАКОНЧИЛАСЬ ===");
    }
    
    // Запоминаем номер клавиши на экране (0-23)
    public void recordNote(int keyNumber) {
        if (isRecording) {
            currentRecording.add(keyNumber);
            System.out.println("Записана клавиша: " + keyNumber);
        }
    }
    
    public void playMelody(int melodyIndex, Piano piano) {
        if (playThread != null && playThread.isAlive()) {
            stopPlaybackFlag = true;
            try {
                playThread.join(100);
            } catch (InterruptedException e) {}
        }
        
        if (melodyIndex < 0 || melodyIndex >= savedMelodies.size()) {
            System.out.println("Нет такой мелодии");
            return;
        }
        
        List<Integer> melody = savedMelodies.get(melodyIndex);
        System.out.println("Воспроизвожу мелодию, нот: " + melody.size());
        
        stopPlaybackFlag = false;
        playThread = new Thread(() -> {
            for (int i = 0; i < melody.size() && !stopPlaybackFlag; i++) {
                int keyNum = melody.get(i);
                piano.playKey(keyNum);
                try {
                    Thread.sleep(350);
                } catch (InterruptedException e) {
                    break;
                }
                piano.releaseKey(keyNum);
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    break;
                }
            }
            System.out.println("Воспроизведение закончено");
            playThread = null;
        });
        playThread.start();
    }
    
    public void stopPlayback() {
        if (playThread != null && playThread.isAlive()) {
            stopPlaybackFlag = true;
            playThread.interrupt();
        }
    }
    
    public List<String> getMelodyList() {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < savedMelodies.size(); i++) {
            list.add("Мелодия " + (i + 1));
        }
        return list;
    }
    
    public int getMelodiesCount() {
        return savedMelodies.size();
    }
    
    public boolean isRecording() {
        return isRecording;
    }
}