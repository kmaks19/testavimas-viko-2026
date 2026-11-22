# Internetinė žaidimų parduotuvė
Internetinė žaidimų parduotuvė sukurta „Java“ ir „Spring Boot“ framework pagrindu
modulinė REST API sistema. Projekto Backend buvo sukurtas dalykui kaip projektas „Web Services“. 
Tolimesnėje eigoje projekto bazė buvo panaudota „Programinių sistemų testavimas“ studijų dalyke
kaip projektas kuriame įgyvendintas Unit/API testavimas naudojant JUnit ir Mockito.

## 1. Sistemos aprašymas

| Modulis | Paskirtis                                                                 |
|---------|---------------------------------------------------------------------------|
| `user`  | Naudotojų ir klientų profilių kūrimas, peržiūra bei redagavimas           |
| `game`  | Žaidimų, žanrų, leidėjų, atsiliepimų bei kitų katalogų duomenų valdymas   |
| `cart`  | Žaidimų pridėjimas į pirkinių krepšėlį, jų kiekių keitimas ir pašalinimas |
| `order` | Užsakymų kūrimas ir valdymas, mokėjimų informacijos apdorojimas           |

## 2. Komandos nariai - PI24
| Narys | Atsakomybės                                                                                                       |
|---|-------------------------------------------------------------------------------------------------------------------|
| Karolis Makselis | game, user modulių Unit/API testų implementacija, Continous Integration įgyvendinimas, README.md aprašo sudarymas |
| Lukas Starkus | cart, order modulių Unit/API testų implementacija, QUALITY_STRATEGY.md aprašo sudarymas                           |

## 3. Reikalinga aplinka
| Įrankis | Versija                              |
|---|--------------------------------------|
| Java (JDK) | 25                                   |
| Gradle | 9.5.1 (naudojamas gradlew)           |
| Docker | Docker Desktop su Docker Compose v2  |
| PostgreSQL | 18 (paleidžiama Docker konteineryje) |

# 4. Įdiegimas
```bash
git clone https://github.com/kmaks19/testavimas-viko-2026.git
cd testavimas-viko-2026
./gradlew build -x test
```

„Gradle Wrapper“ automatiškai atsisiunčia reikiamą „Gradle“ versiją ir projekto priklausomybes.

## 5. Programos paleidimas
```bash
docker compose up -d
```

- API: http://localhost:9015
- Swagger UI: http://localhost:9015/swagger-ui/index.html

Sustabdymas:
```bash
docker compose down
```

Pašalinimas:
```bash
docker compose down -v
```

# 6. Testų paleidimas
Visus Unit ir API testus paleisti iš projekto šakninio katalogo (angl. root folder)
```bash
./gradlew clean test
```

Testams naudojami JUnit ir Mockito ir Spring MockMvc. Po testų automatiškai sugeneruojamos
JaCoCo padengimo ataskaitos. Prireikus ataskaitas galima sugeneruoti pakartotinai paleidžiant komandą:
```bash
./gradlew jacocoTestReport
```

Kiekviena ataskaita egzistuoja:
```bash
modules/(modulio_pavadinimas)/build/reports/jacoco/test/html/index.html
```

| Modulis | Testų skaičius | Sėkmingi testai | Instrukcijų padengimas |
|---|---:|---:|---:|
| `user` | 17 | 17 | 70,1 % |
| `game` | 22 | 22 | 64,6 % |
| `cart` | 15 | 15 | 97,2 % |
| `order` | 20 | 20 | 80,3 % |
| **Iš viso** | **74** | **74** | **71,8 %** |

## 8. GitHub Actions rezultatai

Github Actions darbo eiga automatiškai atlikus git push arba sukūrus / atnaujinus
pull request. Joje įdiegiama Java 25, vykdoma komanda
./gradlew test, pateikiama modulių padengimo suvestinė ir įkeliamas
jacoco-reports ataskaitų artefaktas.

[Vykdymo rezultatai Nr 1.](http://185.80.130.185/projektas/github-paskutinis-push.png)
[Vykdymo rezultatai Nr 2.](http://185.80.130.185/projektas/paskutiniai-workflow.png)
