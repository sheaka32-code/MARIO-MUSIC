package com.example.data

data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long, // in milliseconds
    val color: String, // hex color, e.g., "#FF1493"
    val lyrics: List<LyricLine>,
    val baseFrequency: Float, // Synth base pitch
    val tempo: Int // BPM
) {
    companion object {
        val PRESETS = listOf(
            Track(
                id = 1,
                title = "Atardecer en Tokio",
                artist = "Xperia Synth",
                album = "Walkman Classics",
                duration = 150000L, // 2:30
                color = "#FF1493", // Fuchsia
                lyrics = listOf(
                    LyricLine(0L, "♫ (Introducción Chillout Synth) ♫"),
                    LyricLine(10000L, "Luces de neón se encienden en Shibuya..."),
                    LyricLine(25000L, "La brisa del atardecer empieza a soplar..."),
                    LyricLine(40000L, "El Walkman rosa reproduce tu canción favorita..."),
                    LyricLine(55000L, "Un eco analógico resuena en la distancia..."),
                    LyricLine(70000L, "♫ (Solo de sintetizador melódico) ♫"),
                    LyricLine(95000L, "Caminando sin rumbo bajo el cielo violeta..."),
                    LyricLine(110000L, "Sony Xperia en mi mano, ritmo en mis oídos..."),
                    LyricLine(125000L, "El día termina, pero la música nunca duerme..."),
                    LyricLine(140000L, "♫ (Desvanecimiento suave) ♫")
                ),
                baseFrequency = 220.0f, // A3
                tempo = 90
            ),
            Track(
                id = 2,
                title = "Sony Beats",
                artist = "Xperia Synth",
                album = "Sony Beats & Rhythms",
                duration = 180000L, // 3:00
                color = "#8A2BE2", // BlueViolet
                lyrics = listOf(
                    LyricLine(0L, "♫ (Golpe de bajo analógico profundo) ♫"),
                    LyricLine(15000L, "Siente la vibración de ClearAudio+"),
                    LyricLine(30000L, "Bajos definidos, frecuencias puras..."),
                    LyricLine(45000L, "El ecualizador dibuja olas en el aire..."),
                    LyricLine(60000L, "Baila al ritmo de la herencia Walkman..."),
                    LyricLine(75000L, "♫ (Sección rítmica intensa) ♫"),
                    LyricLine(105000L, "La ingeniería del sonido cobra vida..."),
                    LyricLine(120000L, "El espectro brilla con colores eléctricos..."),
                    LyricLine(135000L, "No hay ruidos fuera, solo tú y el beat..."),
                    LyricLine(150000L, "♫ (Outro rítmico con eco) ♫")
                ),
                baseFrequency = 146.83f, // D3 (punchy bass)
                tempo = 110
            ),
            Track(
                id = 3,
                title = "Luz de Neón",
                artist = "Xperia Synth",
                album = "Retro Dreamwave",
                duration = 160000L, // 2:40
                color = "#FF007F", // Neon Pink
                lyrics = listOf(
                    LyricLine(0L, "♫ (Arpegio rápido retro-futurista) ♫"),
                    LyricLine(12000L, "Viajando por la autopista del año 1988..."),
                    LyricLine(24000L, "Sintetizadores calientes brillando en la oscuridad..."),
                    LyricLine(36000L, "La firma rosa de Sony marca el camino..."),
                    LyricLine(48000L, "¡Siente la energía del futuro retro!"),
                    LyricLine(60000L, "♫ (Crescendo de ondas de diente de sierra) ♫"),
                    LyricLine(85000L, "Reflejos de cromo en el parabrisas..."),
                    LyricLine(100000L, "Frecuencias analógicas alimentando el alma..."),
                    LyricLine(115000L, "La noche es joven y el sonido es infinito..."),
                    LyricLine(130000L, "♫ (Arpegio final decreciente) ♫")
                ),
                baseFrequency = 329.63f, // E4 (bright lead)
                tempo = 120
            ),
            Track(
                id = 4,
                title = "Silencio Analógico",
                artist = "Xperia Synth",
                album = "Walkman Classics",
                duration = 200000L, // 3:20
                color = "#4B0082", // Indigo
                lyrics = listOf(
                    LyricLine(0L, "♫ (Ondas sinusoidales relajantes) ♫"),
                    LyricLine(20000L, "Respira profundo, deja que el sonido te envuelva..."),
                    LyricLine(40000L, "Frecuencias puras sanando el estrés diario..."),
                    LyricLine(60000L, "Un viaje meditativo a través del sonido..."),
                    LyricLine(80000L, "♫ (Tonos binaurales armónicos) ♫"),
                    LyricLine(110000L, "Bajo la lluvia, el Walkman es tu refugio..."),
                    LyricLine(130000L, "Un piano eléctrico flota en un mar analógico..."),
                    LyricLine(150000L, "La paz mental se codifica en 16 bits..."),
                    LyricLine(175000L, "♫ (Desvanecimiento profundo y pacífico) ♫")
                ),
                baseFrequency = 110.00f, // A2 (warm root note)
                tempo = 70
            ),
            Track(
                id = 5,
                title = "Onda Rosa",
                artist = "Xperia Synth",
                album = "Sony Beats & Rhythms",
                duration = 140000L, // 2:20
                color = "#FF69B4", // Hot Pink
                lyrics = listOf(
                    LyricLine(0L, "♫ (Carillón brillante y arpegio alto) ♫"),
                    LyricLine(10000L, "El icónico logotipo rosa de Walkman parpadea..."),
                    LyricLine(22000L, "Sinfonía de ensueño flotando en las nubes..."),
                    LyricLine(35000L, "Felicidad digitalizada en tu Xperia..."),
                    LyricLine(50000L, "Tus recuerdos se visten de rosa fucsia..."),
                    LyricLine(65000L, "♫ (Cascada de notas cristalinas) ♫"),
                    LyricLine(90000L, "Dulzura musical esculpida en silicio..."),
                    LyricLine(105000L, "El eco del ayer se une al mañana..."),
                    LyricLine(120000L, "♫ (Arpegio en desvanecimiento brillante) ♫")
                ),
                baseFrequency = 440.00f, // A4
                tempo = 100
            )
        )
    }
}

data class LyricLine(
    val timestampMs: Long,
    val text: String
)
