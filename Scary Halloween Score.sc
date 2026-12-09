/*

Piano Notes score. Really weird, but good. This program takes a saw wave, plays a sequence of frequencies using pbind, and sounds kind of weird at the beginning, however, using prand, we get a sequence of notes that in and of itself, don't sound that great either, BUT if you have read up to this point without boring you, that means I have piqued your interest. Once we play both of them at the same time, it sounds like a scary, goofy, cartoon halloween organ score and considering that halloween is around the corner, why not? Once again, Enjoy the chaos. :-)

*/


/* first, we need a synth def
*/
SynthDef(\pianoinstrument, {arg out = 0, freq=440, gate = 1, amp = 0.1, pan = 0;
	var signal = Saw.ar(freq, amp);          // initializing a signal that consists of a saw wave( based on assigned frequency and amplitude
	var env = EnvGen.kr(Env.adsr(), gate, doneAction: 2);
	                                        // This is an Envelope Generator, it using the assigned gate and control rate to modulate the envelope of the sound, without this, our system would clip like crazy, providing an interesting tone for merzbow, but not us.
	Out.ar(out, Pan2.ar(signal, pan, env)); // takes the output, using our signal and envelope.
}).add;


Pbind(
	                                        // this is our sequencer. We will use this to play a sequence of frequencies, or any other parameter we would like to modulate as the sequence progresses
	\instrument, \pianoinstrument,
	\freq, Pseq([1318.51, 1479.98, 987.77, 1108.73, 1174.66, 1396.91, 1318.51, 1046.50, 987.77, 1396.91, 1174.66, 1048.50],inf),
	                                       // this is the frequencys of the notes of the piano sheets, to be honest, I do not read theory well, but I knew enough to translate these notes, but due to discrepancy, were not translated, however, they produced extremely interesting tones. These frequencies are played infinitely many times.
).play;


Pbind(
	\instrument, \pianoinstrument,
	\freq, Prand([1318.51, 1479.98, 987.77, 1108.73, 1174.66, 1396.91, 1318.51, 1046.50, 987.77, 1396.91, 1174.66, 1048.50],inf),
	                                       //this is essentially the same thing, however, all frequencies are played randomly. I find Prand to be quite interesting, its kind of making the music by itself. Really crazy thing to think about.
	\dur, Pseq([0.125, 0.25, 0.125, 0.25, 0.125, 0.25, 0.125, 0.25, 0.125, 0.25, 0.125, 0.25], inf),
	                                       // this is our duration times for each note, looped infinitely many times. This is to provide a certain sense of velocity and repetition
).play


