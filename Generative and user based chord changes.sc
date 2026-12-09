
/*

Description of program- This is a generative piece of ambient music inspired by open source projects, the modifications I have made are in regards to control rate modulation, midi information, sequencing and wavetable choices. This is a demo and representation of my final project in regards to the modules and the way the code is structured. The way this code is structured is putting all modifications into data structures rather than abstracting them into routines and subroutines. I have learnt a lot of new and different tools to deal with supercollider such as ir, control rate modulation and efficient abstraction and probability based selection in functions into user-defined functions.


My idea to write chords was rather difficult, it involved a bit of grunt work through writing forks and subroutines that performs a while loop and plays individual pieces, but this actually uses a dictionary and then puts it into array values, then using the synthdef, plays a pseq of these array values. Granted that the CPU power is high, but it's Big(o) notation is probably at the same level as if I were to do it in multiple forks and abstract those forks into other forks and loop those forks to reference variables.

Algorithm- We are first putting frequency coalescent values of chords into a dictionary, then putting those values into an array. We are then putting those values into an array of itself, implementing a 'hyper-array'. Then, using the .choose function, we are choosing random values then scaling the frequency and converting these values into midicps information. Using this information, a pbindef uses a pseq to play an entire array which contains array values, containing dictionary values. All aspects of this synth are being modulated except for a couple of static values, such as pan, phase and amplitude. The pbindef plays the synth, which is a saw, which is filtered by a moog filter, then sent through a reverb.

Please place your cursor anywhere in the code and ctrl+enter/cmd+enter to run the localhost and then run line the line written outside of the pbindef to play the progression.

*/

(


~chords = Dictionary.new;                       //creating a global variable, chords and assigning an empty dictionary to it.
~chords.add(\fifth -> [1, 1.2, 6]);
~chords.add(\maj6 -> [1, 1.3, 1.8, 2]);
~chords.add(\min6 -> [1, 1.11, 1.78, 2]);
~chords.add(\maj7 -> [1, 1.932, 1.222, 2.1]);      //these values are relative to midicps information to create chord structures. These are not really the chords the labels state, those are the names given to the dictionary elements, the values have gone through revisions and changes multiple times.


~notes = [
	{~chords[\fifth].choose}!8* 50.midicps,
	{~chords[\maj6].choose}!8* 50.midicps,
	{~chords[\fifth].choose}!8* 60.midicps,
	{~chords[\min6].choose}!8* 39.midicps        //we are inserting the dictionary values as array values and then putting those array values into arrays (the exclamation mark) and then choosing random elements for a bit of 'self'-generated music, and then converting it into midicps information, so that we can 'play' the chords.
];


s.waitForBoot({
	s.sync;

	// instrument definition
	SynthDef.new(\pulse, {
		var sig, env;
		env = Env.asr(\atk.ir(0.05), 0.75, \rel.ir(2)).kr(2, \gate.kr(1)); //setting the envelope to static values that do not change. This plays a rather slow release envelope.
		sig = MoogFF.ar(Saw.ar(
			\freq.kr(220) + SinOsc.kr({Rand(2, 3)}, 0, {Rand(0.1, 2.0)}),// slight frequency modulation through sine oscillation between set values of 2 and 3, at width 0 and adding to the amplitude by random range from 0.1 to 2.0
			{Rand(0.0, 2pi)}, // phase shifting randomly from 0 to 2 pi.
			SinOsc.kr({Rand(1/60, 3/60)}))//amplitude scaling via control rate modulation from values of 1/60 to 3/60 for the sin oscillator
		, 4000, 3, 0, 3, 0); //applying a Moog Filter on a saw at cutoff 4000 Hertz and at a gain factor of 3

		sig = FreeVerb.ar(sig, 0.4, 1, 0.5, 1,0);//running the signal through reverb.
		sig = sig* env * \amp.kr(0.2, 0.9);
		sig = Pan2.ar(sig, SinOsc.kr(\panfreq.ir(1/10), {Rand(0.0, pi)}, {Rand(0.1, 0.99)}));//panning modulation via a low frequency sine oscillator, based on phase from 0 to pi and amplitude scale from random values 0.1 to 0.99
		Out.ar(\out.kr(0), sig); //output of entire sum
	}).add;
	s.sync;


	Pbindef(\changingsynth,
		\instrument, \pulse,
		\freq, Pseq(~notes,inf),//playing the entire dictionary within the array within the pseq as frequency argument.
		\amp, 0.06,
		\dur, Pwhite(18, 30),// this is an interesting function that I came across, it selects random values with uniform distribution, as in, rather than just selecting random values, it does so with equal probability on all values over a given range.
		\atk, Pwhite(3.2, 4),
		\legato, 1.1,
		\out, 0
	);
	s.sync;
	"done".postln;

});
)
Pbindef(\changingsynth).play;  //Please run this line to play the chord progression.

//pbindef is also a new function I have come across. Highly abstracted nature which involves incremented events and referencing.
























