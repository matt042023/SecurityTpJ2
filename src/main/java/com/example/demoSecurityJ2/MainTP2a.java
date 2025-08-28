package com.example.demoSecurityJ2;

import java.util.Scanner;

/**
 * Classe principale pour exécuter toutes les parties du TP2a
 * TP Spring Security - Hashage
 *
 * @author Matthieu - Formation Java Spring Boot
 */
public class MainTP2a {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);

		System.out.println("╔══════════════════════════════════════════════════════════╗");
		System.out.println("║              TP 2a - SPRING SECURITY                    ║");
		System.out.println("║                    HASHAGE                              ║");
		System.out.println("╚══════════════════════════════════════════════════════════╝");
		System.out.println();

		boolean continuer = true;

		while (continuer) {
			afficherMenu();
			int choix = lireChoix(scanner);

			switch (choix) {
				case 1:
					executerPartie1();
					break;
				case 2:
					executerPartie2();
					break;
				case 3:
					executerPartie3();
					break;
				case 4:
					executerPartie4();
					break;
				case 5:
					executerToutesLesParties();
					break;
				case 0:
					continuer = false;
					break;
				default:
					System.out.println("❌ Choix invalide. Veuillez réessayer.");
			}

			if (continuer) {
				System.out.println("\nAppuyez sur Entrée pour continuer...");
				scanner.nextLine();
				clearScreen();
			}
		}

		System.out.println("\n🎓 Fin du TP ! Excellent travail Matthieu !");
		System.out.println("💡 Concepts maîtrisés :");
		System.out.println("   - SHA-256 : Hash cryptographique");
		System.out.println("   - Proof of Work : Mining blockchain");
		System.out.println("   - BCrypt : Hash adaptatif sécurisé");
		System.out.println("   - HMAC : Authentification de message");

		scanner.close();
	}

	private static void afficherMenu() {
		System.out.println("┌─────────────────────────────────────────────────────────┐");
		System.out.println("│                    MENU PRINCIPAL                      │");
		System.out.println("├─────────────────────────────────────────────────────────┤");
		System.out.println("│ 1. Partie 1 - SHA-256 (Hash simple)                   │");
		System.out.println("│ 2. Partie 2 - Proof of Work (Mining)                  │");
		System.out.println("│ 3. Partie 3 - BCrypt (Hash adaptatif)                  │");
		System.out.println("│ 4. Partie 4 - HMAC-SHA256 (Hash avec clé)             │");
		System.out.println("│ 5. Exécuter toutes les parties                         │");
		System.out.println("│ 0. Quitter                                             │");
		System.out.println("└─────────────────────────────────────────────────────────┘");
		System.out.print("Votre choix : ");
	}

	private static int lireChoix(Scanner scanner) {
		try {
			return Integer.parseInt(scanner.nextLine().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private static void executerPartie1() {
		System.out.println("\n" + "=".repeat(60));
		System.out.println("EXÉCUTION PARTIE 1 - SHA-256");
		System.out.println("=".repeat(60));
		Sha256Part1.main(new String[]{});
	}

	private static void executerPartie2() {
		System.out.println("\n" + "=".repeat(60));
		System.out.println("EXÉCUTION PARTIE 2 - PROOF OF WORK");
		System.out.println("=".repeat(60));
		System.out.println("⚠️  Attention : Cette partie peut prendre quelques minutes...");
		Sha256Part2.main(new String[]{});
	}

	private static void executerPartie3() {
		System.out.println("\n" + "=".repeat(60));
		System.out.println("EXÉCUTION PARTIE 3 - BCRYPT");
		System.out.println("=".repeat(60));
		BcryptPart3.main(new String[]{});
	}

	private static void executerPartie4() {
		System.out.println("\n" + "=".repeat(60));
		System.out.println("EXÉCUTION PARTIE 4 - HMAC-SHA256");
		System.out.println("=".repeat(60));
		HmacPart4.main(new String[]{});
	}

	private static void executerToutesLesParties() {
		System.out.println("\n" + "=".repeat(60));
		System.out.println("EXÉCUTION COMPLÈTE DU TP");
		System.out.println("=".repeat(60));

		System.out.println("🚀 Démarrage de l'exécution complète...\n");

		// Partie 1
		executerPartie1();
		attendreContinuation();

		// Partie 2
		executerPartie2();
		attendreContinuation();

		// Partie 3
		executerPartie3();
		attendreContinuation();

		// Partie 4
		executerPartie4();

		System.out.println("\n🎉 Toutes les parties ont été exécutées avec succès !");
	}

	private static void attendreContinuation() {
		System.out.println("\n" + "-".repeat(60));
		System.out.println("⏸️  Pause entre les parties - Appuyez sur Entrée pour continuer...");
		System.out.println("-".repeat(60));
		try {
			System.in.read();
		} catch (Exception e) {
			// Ignore
		}
	}

	private static void clearScreen() {
		// Simulation de clear screen (ne fonctionne pas dans tous les terminaux)
		for (int i = 0; i < 3; i++) {
			System.out.println();
		}
	}
}