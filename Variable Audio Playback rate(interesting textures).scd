/* This is a sampler that manipulates audio playback rate for very interesting and grainy textures as well as manipulating a reverb through a knob. Please be careful while playing this back, it uses a lot of CPU, there is a lot of possible clipping and extensive memory use, I would advise against wearing headphones for this piece.
*/

s.boot();

(
~main_data = Buffer.read(s,"C:/Users/Shaun/OneDrive/Desktop/Everything/projects and waveforms/2021/August16/waveforms/sampled sound ancestors_1.wav");



SynthDef(\playBuf,{ arg out = 0, rate = 1, bufnum, da = 2;
	var signal;
	signal = PlayBuf.ar(1, bufnum, BufRateScale.kr(bufnum)*rate, doneAction:da );
	Out.ar(out, signal ! 2)
}).add;


Window.closeAll;
w=Window("SAMPLER", Rect(546, 132, 1330, 349.0),false).front.alwaysOnTop_(true)
.background_(Color(0.6,0.6,0.6));

~slider=Slider(w, Rect(110,40,1120,40))   //Slide that sets the rate of the synth to the values of the slider itself
	.background_(Color(0.7,0.8,0.4))
	.action_({
		|obj|
		var tfq;
		tfq=obj.value.postln;
	Synth(\playBuf).set(\rate, tfq);

});

x=Synth(\playBuf, [\bufnum, ~main_data.bufnum]);    //We are using the global variable, main data as the bufnum structure.
)
)



