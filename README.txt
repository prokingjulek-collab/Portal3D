Portal3D 1.0.0 – projekt źródłowy

Wymagania: Java 21, Maven, Paper 1.21.4.
Budowanie: mvn clean package
Wynik: target/Portal3D-1.0.0.jar

Plugin wykrywa inventory holder getCase o nazwie klasy SpinAnimationHolder i odczytuje getWinItem()/getWinnerItemCase() refleksją. Nie wywołuje RewardsManager i nie przyznaje nagród.
Komenda /portal3d uruchamia testową animację z diamentem.

UWAGA: To projekt startowy do testów. Wykrywanie momentu wyniku zależy od implementacji getCase 4.0.6. Przed instalacją na serwerze należy zbudować i przetestować na kopii serwera.
