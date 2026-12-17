# MissionFacile

Produit de mise en relation entre entreprises et consultants/freelances IT, présenté sur le site de PROFACILE SRL.

Le backend existant se trouve dans `backend/` (ancien consulting-service). Son identifiant technique reste consulting-service pour conserver la compatibilité des API, de Maven et de Docker. Aucune interface autonome dédiée n'a été identifiée dans ce projet.

Le service se lance depuis la racine du dépôt via le profil Docker Compose `full`. Les dépendances partagées sont conservées dans ce même dépôt.
Le backend historique attend `JWT_SECRET`, `SPRING_SECURITY_USER_PASSWORD` et, sous Docker, `DB_PASSWORD`.
