# Self Service Quality Assessment For Teams

## Kwestie
Afgelopen jaar (2024) zijn door Mission Control Software Delivery 106 softwarekwaliteit analyses gedaan. In deze analyse worden 120 normen langsgelopen die voortvloeien uit ISO25010. Een klein 
deel van deze normen kan worden geautomatiseerd door statische analyse tools zoals Sonar en Sigrid, maar het 
analyseren van het softwarelandschap is een tijdrovende klus.
Voor 2025 is er vanuit het LT Digitalisering als doel gesteld dat voor alle applicaties binnen Alliander software kwaliteit inzichtelijk is. Daarbij hoort dat we zich hebben op welke risico's we op dit moment lopen. De huidige methodes zijn niet schaalbaar genoeg om de  +/- 2500 applicaties die Alliander Digitalisering kent te kunnen ana-lyseren binnen een jaar. Het is voor Mission Control dus niet mogelijk om met de huidige methodes te voldoen aan de doelen van het LT digitalisering. Om schaalbaar inzicht te bieden in de staat van het softwarelandschap moet er gekeken worden naar andere manieren van meten.

## Doel
Na afloop van het project is er een eerste versie gemaakt van de self assessment tool. Hiervoor moet 
werkende applicatie zijn ontwikkeld bestaande uit een front-end en back-end met een zelf uitgewerkte 
architectuur. De applicatie geeft aan welke normen moeten worden langsgelopen en hoe deze moeten 
worden ingevuld. Gebruikers kunnen de self assessment invullen, aanpassen, opslaan en verwijderen. 
De echte integratie met het Alliander landschap is geen onderdeel van deze stage, er wordt 
geprogrammeerd tegen interfaces. De applicatie voldoet aan de softwarekwaliteitsnormen die Mission 
Control heeft gesteld.

## Gebruik
### Environment Variables
De applicatie gebruikt een environment variable genaamd GHUB_PAT, hierin moet een github token in zitten met repository read privileges

Voor zo'n token, ga naar settings > developer settings > personal access tokens > fine-grained tokens > generate new token
kies vervolgens een optie met read-access zoals public repositories of all repositories
Zet deze token in de environment variables als GHUB_PAT
### Normset
Momenteel wordt een mock implementatie van de NormData gebruikt voor de proof of concept. Je kan deze interface zelf implementeren voor je eigen normset.

## Voor repo eigenaar
In de secrets zit een GHUB_PAT om de tests mee te kunnen draaien, als deze verlopen is falen de tests en slaagt de build niet bij een pull request.

## Frontend
De frontend voor deze applicatie is beschikbaar op https://github.com/Alliander/self-assessment-frontend



