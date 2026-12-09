

s.boot();

//This is a composition of both, bass music and IDM, where pulses and high freqeuncy information is played thanks to osc data and processing, while the bass tones are played by supercollider, to make it seem like a space adventure, enjoy!!


SynthDef(\bass, { arg out=0, freq=3000, amp=5, pan=0, cutoff=1000, gate = 0.3;
	var sig = LPF.ar( SinOsc.ar(freq, amp), cutoff, 2);
	var env = EnvGen.kr(Env.perc(), gate, doneAction: 2);
	Out.ar(out, Pan2.ar(sig, pan, env) );
}).add; //simple synth def, applies a low pass filter to a sine wave and a relatively short envelope to the output.


SynthDef(\chordSynth, {arg freq=333, amp=0.4, pan=0.0, dur=0.41; // the arguments
var signal, env;
	env = EnvGen.ar(Env.perc(0.001, dur), doneAction:2);
	signal = LFTri.ar(freq, 0, amp) * env;
	signal = Pan2.ar(signal, pan);
	Out.ar(0, signal);
}).add;// this is used as a chord synth in the fork routines, simple triangle wave with a short envelope.



(
OSCdef(\chordListener, {
	Synth('chordSynth', [pitch:50.rrand(600)]);
}, "/playPattern"); //an osc def, that plays the synth chordsynth when a message, playPattern is received.
)



(
OSCdef(\bassListener, {
	arg msg;
	Synth('bass', [pitch:msg[1]*400+60]);
}, "/playPattern"); //an osc def, this plays the bass synth when playPattern is received from processing
)



//all of the following code is encapsulated into a fork routine to modularize and keep things simple, while running the code, run the entire fork such that there are no timing issues and it is easy to play.

//starting from this next curly bracket, please highlight the code, then run it as it will not work otherwise.
{
a = Array.fill(300, {800.rand});//array filled with 300 random numbers from 0-800
b = Array.fill(300, {7000.rand});//array filled with 300 random numbers from 0-7000
c = Array.fill(300);//empty array

	//three data structures, used for frequency information. As we will see.


{

        299 do:
        (
		{
            arg i;
				Synth(\bass, [\freq, a[i]].collect(_.cpsmidi) ); //increments the index 299 times (there are 300 elements in an array including 0), and converts that information into cpsmidi information
			2.5.wait;
			i.postln;

})
}.fork;


{

        299 do:
        (
		{

            arg i;
			Synth(\chordSynth, [\freq, b[i]].collect(_.cpsmidi) );
			c.insert(i,(b[i]-5));//this is an attempt to make a chord like structure by adding beat frequencies
			Synth(\chordSynth, [\freq, c[i]].collect(_.cpsmidi) );//this is why we need the empty array, so that we can play the beat frequencies at the same time
			3.3.wait;
			i.postln;

})
}.fork;

{

        299 do:
        (
		{

            arg i;
			Synth(\chordSynth, [\freq, b[i]].collect(_.cpsmidi) );
			c.insert(i,(b[i]+5));// in this case, we are just making another higher beat frequency and converting everything to cpsmidi.
			Synth(\chordSynth, [\freq, c[i]].collect(_.cpsmidi) );
			2.9.wait;
			i.postln;

})
}.fork;

}.fork;

/*
Please copy and paste this code into processing, as it is. The special characters are just the local formatting of processing

Over here, the star speed and star amount is much higher, and correlates to a sound that is more indicative of a star itself.

import oscP5.*;
import netP5.*;

int AMOUNT = 65;
float[] x = new float[AMOUNT];
float[] y = new float[AMOUNT];
float[] speed = new float[AMOUNT];

OscP5 osc;
NetAddress supercollider;// where to send
void setup() {
  size(500, 400);
  background(0);
  stroke(255);
  strokeWeight(5);

  osc = new OscP5(this, 12000);//port number if we want to receive any data
  supercollider = new NetAddress("127.0.0.1", 57120);//here's my localhost

  int i = 0;
  while(i < AMOUNT) {
    x[i] = random(0, width);
    y[i] = random(0, height);
    speed[i] = random(1, 5);
    i = i + 1;
  }
}

void draw() {
  background(0);

  int i = 0;
  while(i < AMOUNT) {
    point(x[i], y[i]);

    x[i] = x[i] - speed[i];
    if(x[i] < 0) {
      OscMessage msg = new OscMessage("/playPattern");
      msg.add(map(y[i], 0, height, 0, 1));//vertical position of star (between 0-400), map it between 0-1
      osc.send(msg, supercollider);
      x[i] = width;
    }
    i = i + 1;
  }
}

*/



