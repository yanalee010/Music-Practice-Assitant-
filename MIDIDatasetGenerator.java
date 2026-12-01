import javax.sound.midi.*;
import java.io.File;
import java.io.IOException;

public class MIDIDatasetGenerator {
    private static final int RESOLUTION = 480;
    private static final int TEMPO = 500000;
    private static final int VELOCITY = 80;
    private static final int NOTE_DURATION = 360;
    
    private static final int[] MELODY = {60, 62, 64, 65, 67, 69, 71, 72};

    private static void addTempo(Track track) throws InvalidMidiDataException {
        MetaMessage tempoMessage = new MetaMessage();

        byte[] tempoData = {
            (byte) (TEMPO >> 16),
            (byte) (TEMPO >> 8),
            (byte) TEMPO 
        };
        tempoMessage.setMessage(0x51, tempoData, 3);

        track.add(new MidiEvent(tempoMessage, 0));
    }
    private static void addNote(Track track, int pitch, long startTick) throws InvalidMidiDataException {
        ShortMessage noteOn = new ShortMessage();

        noteOn.setMessage(ShortMessage.NOTE_ON, 0, pitch, VELOCITY);
        
        track.add(new MidiEvent(noteOn, startTick));
        ShortMessage noteOff= new ShortMessage();
        noteOff.setMessage(ShortMessage.NOTE_OFF, 0, pitch, 0);
        track.add(new MidiEvent(noteOff, startTick + NOTE_DURATION));
    }
    public static void generateReference() throws InvalidMidiDataException, IOException {
        Sequence sequence = new Sequence(Sequence.PPQ, RESOLUTION);
    Track track = sequence.createTrack();
    addTempo(track);
    for (int i = 0; i < MELODY.length; i++) {
        long startTick = (long) i * RESOLUTION;
        addNote(track, MELODY[i], startTick);
    }
    File directory = new File("midi");
    if(!directory.exists()&& !directory.mkdirs()) {
        throw new IOException("Could not create MIDI directory.");
    }
    File output = new File(directory, "01_reference.mid");
    MidiSystem.write(sequence, 0, output);
    System.out.println("Reference MIDI file generated successfully.");
    }
    public static void main(String[] args) {
        try{
            generateReference();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
