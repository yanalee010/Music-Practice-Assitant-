import javax.sound.midi.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class MIDIParser {

    private final Sequence sequence;
    private final String fileName;

    public MIDIParser(String filePath) throws InvalidMidiDataException, IOException {
        if(filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("MIDI file path cannot be empty.");
        }
        File midiFile = new File(filePath);

        if(!midiFile.isFile()) {
            throw new IOException("MIDI file not found: " + filePath);
        }

        sequence = MidiSystem.getSequence(midiFile);
        fileName = midiFile.getName();

        if(sequence.getDivisionType() != Sequence.PPQ) {
            throw new IllegalArgumentException("Only PPQ-based MIDI files are supported.");
        }
    }
    public String getFileName() {
        return fileName;
    }

    public int getTrackCount() {
        return sequence.getTracks().length;
    }

    public int getResolution() {
        return sequence.getResolution();
    }

    public double getDurationInSeconds() {
        return sequence.getMicrosecondLength() / 1000000.0;
    }

    public ArrayList<Long> extractNoteTicks() {

        ArrayList<Long> noteTicks = new ArrayList<>();

        for(Track track : sequence.getTracks()) {
            for(int i = 0; i < track.size(); i++) {
                MidiEvent event = track.get(i);
                MidiMessage message = event.getMessage();

                if(message instanceof ShortMessage) {
                    ShortMessage shortMessage = (ShortMessage) message;

                    if(shortMessage.getCommand() == ShortMessage.NOTE_ON && shortMessage.getData2() > 0) {
                        noteTicks.add(event.getTick());
                    }
                }
            }
        }
        Collections.sort(noteTicks);

        return noteTicks;
    }
    public int getNoteCount() {
        return extractNoteTicks().size();
    }

    public int getTempo() {
        int tempo = 500000;

        for(Track track : sequence.getTracks()) {
            for(int i = 0; i < track.size(); i++) {

                MidiEvent event = track.get(i);
                MidiMessage message = event.getMessage();

                if(message instanceof MetaMessage) {
                    MetaMessage metaMessage = (MetaMessage) message;

                    if(metaMessage.getType() == 0x51) {
                        byte[] data = metaMessage.getData();

                        int detectedTempo = ((data[0] & 0xFF) << 16) | ((data[1] & 0xFF) << 8) | (data[2] & 0xFF);

                        if(detectedTempo <= 0){
                            throw new IllegalArgumentException("Invalid MIDI tempo.");
                        }
                        if(event.getTick() == 0) {
                            tempo = detectedTempo;
                        }
                    }
                }
            }
        }
        for(Track track : sequence.getTracks()) {
            for(int i = 0; i < track.size(); i++) {
                MidiEvent event = track.get(i);
                MidiMessage message = event.getMessage();

                if(message instanceof MetaMessage) {
                    MetaMessage metaMessage = (MetaMessage) message;

                    if(metaMessage.getType() == 0x51 && event.getTick() > 0) {
                        byte[] data = metaMessage.getData();

                        int detectedTempo = ((data[0] & 0xFF) << 16) | ((data[1] & 0xFF) << 8) | (data[2] & 0xFF);

                        if(detectedTempo != tempo) {
                            throw new IllegalArgumentException("Variable tempo is not supported.");
                        }
                    }
                }
            }
        }
        return tempo;
    }
    public double getBPM() {
        return 60000000.0 / getTempo();
    }
    public double[] extractOnsetTimes() {
        ArrayList<Long> noteTicks = extractNoteTicks();

        if(noteTicks.isEmpty()) {
            throw new IllegalArgumentException("MIDI file contains no note events.");
        }

        double[] onsetTimes = new double[noteTicks.size()];

        int tempo = getTempo();
        int resolution = getResolution();
        for(int i = 0; i < noteTicks.size(); i++) {
            onsetTimes[i] = ((double) noteTicks.get(i) / resolution) * (tempo / 1000000.0);
        }
        return onsetTimes;
    }
    public void printFileInformation() {

        System.out.println("File: " + getFileName());
        System.out.println("Tracks: " + getTrackCount());
        System.out.println("Resolution: " + getResolution());
        System.out.println("Number of notes: " + getNoteCount());

        System.out.printf("Tempo: %.2f BPM%n", getBPM());

        System.out.printf("Duration: %.3f seconds%n", getDurationInSeconds());
    }
}