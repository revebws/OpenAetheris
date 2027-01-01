
void main() {
#if defined(PASS_REDUCE)
    gl_FragColor = vec4(1.0 - mbReduce(ivec2(gl_FragCoord.xy)), 0.0, 1.0);
#elif defined(PASS_SPREAD)
    gl_FragColor = vec4(1.0 - mbSpread(ivec2(gl_FragCoord.xy)), 0.0, 1.0);
#elif defined(PASS_GATHER)
    gl_FragColor = mbGather(gl_FragCoord.xy);
#elif defined(PASS_FINISH)
    gl_FragColor = vec4(mbFinish(gl_FragCoord.xy), 1.0);
#elif defined(PASS_ADD)
    gl_FragColor = vec4(mfAdd(ivec2(gl_FragCoord.xy)), 1.0);
#elif defined(PASS_KEEP)
    gl_FragColor = vec4(mfKeep(ivec2(gl_FragCoord.xy)), 1.0);
#elif defined(PASS_SHOW)
    gl_FragColor = mfShow(ivec2(gl_FragCoord.xy));
#endif
}
