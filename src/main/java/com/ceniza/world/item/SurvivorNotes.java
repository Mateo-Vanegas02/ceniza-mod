package com.ceniza.world.item;

import java.util.List;

/** Relatos de supervivientes que aparecen en notas arrugadas por todo el mundo. */
public final class SurvivorNotes {
	public record Note(String title, String author, List<String> pages) {
	}

	private SurvivorNotes() {
	}

	public static final List<Note> NOTES = List.of(
		new Note("Día 1", "Marta R.",
			List.of("Empezó a nevar gris. En la radio decían que era humo del incendio del Instituto Halden y que no saliéramos. Papá salió a mirar el coche y volvió tosiendo.",
				"Por la noche tenía fiebre. Por la mañana ya no respiraba. Al mediodía se levantó.\n\nNo era papá.")),
		new Note("Diario de un guardia", "Cabo Iriarte",
			List.of("Control 14. Nos han dado orden de no dejar pasar a nadie que tosa. Ayer disparamos a un hombre que solo quería agua. Hoy vinieron cuarenta.",
				"Los sacos terreros aguantan, el alambre los frena pero no los para. Quedan dos cajas de munición. Si alguien lee esto: las cajas verdes del fondo son para vosotros.")),
		new Note("No dispares", "Anónimo",
			List.of("El ruido los llama. Cada disparo es una campana de cena. Si tienes que disparar, que sea con silenciador o que sea el último.",
				"Usa el cuchillo, usa la ballesta, usa los pies. Y si oyes un chillido agudo en la oscuridad, corre: es el que avisa a los demás.")),
		new Note("El moho", "Dra. Elena Voss",
			List.of("Muestra 31. El hongo de la ceniza no solo coloniza tejido muerto: forma nódulos del tamaño de un puño que laten como un corazón.",
				"Alrededor de cada nódulo la tierra se vuelve gris y la hierba muere. Los infectados que pisan ese suelo se regeneran. Hay que cortar el nódulo. Hacha, fuego, lo que sea.",
				"Nota personal: he soñado con el latido. Lo oigo aún con los ojos abiertos.")),
		new Note("Lista de la compra", "Javi",
			List.of("- Vendas (o trapos limpios)\n- Pastillas para el dolor\n- Antibióticos: LOS QUE SEAN\n- Latas\n- Pilas\n- Cinta americana\n\nLa farmacia del pueblo ya está vacía. Probar el hospital de campaña del norte.")),
		new Note("Ya no son iguales", "Tomás el Cartero",
			List.of("Los primeros días eran lentos y torpes. Llevo tres semanas contando y algunos han cambiado. Más grandes. Más rápidos. Uno tenía la espalda llena de setas.",
				"Cuanto más tiempo pasa, peor. Si estás leyendo esto al principio, aprovecha. Si lo lees tarde... lo siento.")),
		new Note("Para quien encuentre el búnker", "Teniente Okafor",
			List.of("Sellamos la escotilla del Búnker 7 el día 9. Tenemos raciones para un año y armas para una guerra. Lo que no tenemos es aire limpio.",
				"Si encuentras un mapa marcado con una X roja, es uno de los nuestros. Llévate lo que necesites. Nosotros ya no lo vamos a usar.")),
		new Note("Hospital de campaña", "Enfermero Ruiz",
			List.of("Tres días sin dormir. La mordida no mata rápido: la fiebre sube despacio, días. Hemos visto que con antibióticos a tiempo algunos se salvan.",
				"Los que llegan tarde se atan a la camilla. A las 3 de la mañana uno se soltó. Ya no quedan enfermeros en el ala B.")),
		new Note("Gasolinera", "Lucía",
			List.of("Nos escondimos en la gasolinera de la carretera. Hay comida en lata en la trastienda y combustible en los bidones.",
				"No enciendas las luces. No toques los bidones con la calavera verde, el vapor quema la garganta. Si pasas por aquí, deja algo para el siguiente.")),
		new Note("Los niños preguntan", "Abuela Rosa",
			List.of("Los niños preguntan por qué el cielo es gris. Les digo que el sol está cansado.",
				"No les digo que la ceniza que cae es lo que queda de la ciudad. Ni que la tierra gris del huerto ha empezado a moverse sola.")),
		new Note("Notas de radio", "Operador desconocido",
			List.of("...repito, aquí Torre Norte. Los nidos crecen por la noche. De día sueltan menos, pero nunca se detienen del todo...",
				"...si destruís el corazón el moho deja de avanzar. Repito: el moho deja de avanzar. Cambio...\n\n(estática)")),
		new Note("Último día en el pueblo", "El alcalde",
			List.of("Hemos clavado tablones en todas las ventanas. Las puertas aguantan si son de madera gruesa. Las de cristal no.",
				"Mañana salimos hacia el control militar. Quien quiera quedarse, que se quede. Que Dios os guarde.\n\nP.D.: las llaves del ayuntamiento están debajo del felpudo.")),
		new Note("Instituto Halden", "Archivo interno",
			List.of("PROYECTO ÁMBAR. Nivel 4. El agente fúngico Ceniza-0 mostró afinidad por el tejido nervioso en estado de necrosis.",
				"Incidente del día 0: fallo de contención durante el incendio del laboratorio 3. Las esporas viajaron con el humo. Recomendación: ninguna.")),
		new Note("Caravana", "Dani y Ana",
			List.of("Nos hemos cruzado con otros. Cambiamos munición por vendas. No todos los vivos son amigos, pero tampoco todos son enemigos.",
				"Si encuentras esta nota: el mundo aún se puede reconstruir. Haz un fuego, haz una pared, haz un amigo. En ese orden.")),
		new Note("El hielo", "Sargento Nils",
			List.of("Al norte, en la nieve, el frío los vuelve lentos, pero no los detiene. Montamos un puesto en el glaciar.",
				"Lo que nos preocupa no son los que caminan. Es lo que se oye bajo el hielo cuando todo está en silencio.")),
		new Note("Expedición", "Prof. Alarcón",
			List.of("Teoría: el hongo resiste el calor extremo. Si el origen es subterráneo, la respuesta está abajo, donde arde todo.",
				"Abrimos el portal. Llevamos provisiones para dos semanas. Si no volvemos, buscad el campamento junto a la lava."))
	);
}
