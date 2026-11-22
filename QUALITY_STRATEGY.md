# Testavimo strategija (QUALITY_STRATEGY)

## 1. Projekto aprašymas

Projektas – modulinė žaidimų parduotuvės sistema, sukurta naudojant Java programavimo kalbą ir Spring karkasą. Sistemoje yra keturi pagrindiniai moduliai: `game` (žaidimai, žanrai, leidėjai ir atsiliepimai), `cart` (pirkinių krepšelis), `order` (užsakymai ir mokėjimai) ir `user` (naudotojai ir profiliai).

Testavimo tikslas – patikrinti svarbiausią verslo logiką, API užklausų apdorojimą ir klaidų scenarijus, siekiant sumažinti kritinių defektų riziką.

## 2. Rizika grįstas testavimas (Risk-Based Testing)

Testavimo prioritetai nustatomi pagal galimos klaidos poveikį ir jos atsiradimo tikimybę.

| Kritinė sistemos dalis | Galima rizika | Rizikos lygis | Kaip testuojama |
| --- | --- | --- | --- |
| Užsakymų ir mokėjimų valdymas (`order`) | Neteisingai sukuriamas užsakymas, klaidingai įrašomi mokėjimo duomenys arba neegzistuojantys įrašai. | Aukštas | 	Tikrinamas užsakymų kūrimas, duomenų apdorojimas ir klaidų scenarijai. Naudojami `OrderServiceImplTest`, `PaymentServiceImplTest` ir `OrderControllerApiTest`. |
| Pirkinių krepšelio valdymas (`cart`) | Neteisingai pridedamos, keičiamos arba pašalinamos prekės, klaidinga krepšelio būsena. | Aukštas | Tikrinamas prekių pridėjimas, keitimas, pašalinimas ir klaidingų operacijų apdorojimas. Naudojami `CartServiceImplTest` ir `CartControllerApiTest`. |
| Naudotojų ir profilių valdymas (`user`) | Netinkamai sukuriami ar keičiami naudotojo duomenys, neteisingai apdorojami neegzistuojantys įrašai. | Aukštas | Tikrinamas naudotojų ir profilių kūrimas, keitimas bei neegzistuojančių įrašų apdorojimas. Naudojami `UserServiceImplTest`, `ClientProfileServiceImplTest`, `UserControllerApiTest` ir `ClientProfileControllerApiTest`. |

Testuojant buvo įgyvendintos scenarijų grupės:

- **Sėkmingi atvejai (Happy Path):** operacijos su teisingais duomenimis.
- **Ribiniai atvejai (Edge Cases):** tuščios kolekcijos, ribinės reikšmės ir neegzistuojantys įrašai.
- **Klaidingi atvejai (Negative Tests):** neteisinga įvestis, nesėkmingos operacijos ir tikėtinos išimtys.

## 3. Testų piramidė

Projekte naudojami šie testavimo lygiai:

### 3.1. JUnit (vienetų) testai

Vienetų testai tikrina paslaugų sluoksnio verslo logiką. Naudojami **JUnit** ir **Mockito**, kad būtų galima pakeisti priklausomybes imitacijomis (mock objektais) ir tikrinti konkretaus metodo elgseną.


### 3.2. API testai

API testai tikrina HTTP užklausų apdorojimą valdiklių (controller) sluoksnyje. Tam naudojamas **Spring MockMvc**. Šiais testais tikrinama, kaip sistema tinkamai apdoroja užklausas ir grąžina laukiamus HTTP atsakymus.

API testų pavyzdžiai:

- `CartControllerApiTest`;
- `OrderControllerApiTest`;
- `UserControllerApiTest` ir `ClientProfileControllerApiTest`;
- `GameControllerApiTest` ir `ReviewControllerApiTest`.


## 4. Testavimo įrankiai ir kokybės kriterijai

- **Java, Gradle** – projekto kūrimas ir testų vykdymas.
- **JUnit** – automatizuoti testai.
- **Mockito** – priklausomybių imitavimas vienetų testuose.
- **Spring MockMvc** – HTTP API testavimas.
- **JaCoCo / Code Coverage** – numatoma naudoti kodo padengimui matuoti.
- **GitHub Actions** – automatizuotas testų vykdymas.

