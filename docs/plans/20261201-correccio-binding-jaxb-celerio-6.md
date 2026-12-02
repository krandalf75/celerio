# Pla de correcció del binding XML de Celerio 6

**Data:** 2026-12-01
**Estat:** completat el 2026-12-01
**Repositori/versió:** Celerio, `master`, versió `6.0.25`
**Àrea:** `celerio-engine` i proves del reactor Celerio.

## Què s'espera en acabar aquest pla

El model de configuració de Celerio ha de llegir correctament, amb els loaders
reals, tots els constructes XML vàlids descrits per `celerio.xsd`. Les proves han
de cobrir tots els elements, atributs i valors enum declarats a l'esquema, i
demostrar que els valors arriben als models Java sense desaparèixer per manca
de mapping o anotacions. També han de comprovar el lookup de `columnConfigs` i
que `EntityFactory` aplica els valors carregats.

Les proves del motor demostraran que els valors i les estructures niades
continuen disponibles a `EntityFactory`. Les proves existents dels mòduls
afectats hauran de passar. Aquest pla no inclou canvis a cap aplicació
consumidora ni la publicació d'un artefacte.

## Estat observat

- El checkout actual és el repositori font de Celerio, branca `master`, i el
  POM arrel declara `6.0.25`. `celerio-engine` conté els tipus afectats.
- `celerio-engine/src/main/resources/applicationContext-celerio.xml` configura
  `celerioMarshaller` com a `Jaxb2Marshaller`; `CelerioLoader` l'exposa com a
  `Unmarshaller`.
- `EntityConfig` té `label`, `columnConfigs` i
  `columnConfigByColumnName`. `setColumnConfigs()` construeix l'índex, però una
  càrrega JAXB que ompli directament la llista no passa necessàriament pel setter.
- `ColumnConfig` conté propietats com `columnName`, `label`, `searchResult`,
  `businessKey` i `selectLabel`; el binding actual no reflecteix tots els
  atributs descrits per l'XSD de referència.
- A l'XSD descarregat, `entityConfig` declara 12 atributs i 9 elements directes;
  `columnConfig` declara 40 atributs i 14 elements directes. Aquesta és la
  cobertura que cal inventariar i provar, no només els camps de la reproducció
  mínima.
- Hi ha una prova de `MetadataLoader` a
  `celerio-engine/src/test/java/com/jaxio/celerio/configuration/database/support/CelerioLoaderTest.java`,
  però no una prova equivalent per a `CelerioLoader` i `EntityConfig`.
- No hi havia cap `celerio.xsd` al checkout Git de Celerio. S'ha descarregat la
  còpia indicada per l'usuari des de
  `https://github.com/jaxio/celerio-angular-quickstart/blob/master/quickstart-conf/celerio.xsd`
  a `celerio-engine/src/test/resources/celerio.xsd`. El SHA-256 del fitxer
  descarregat és
  `7eefd66b1fce214de2ab22f8410ef153db173a111de796367aacc0132348e48d`. Aquest
  recurs només serveix per validar fixtures del motor Celerio.
- L'XSD extern original declara 3 elements arrel (`celerio`, `metadata`,
  `celerioPack`), 51 tipus complexos, 23 tipus simples amb 253 valors enum,
  176 elements i 215 atributs. L'XSD local amplia el tipus `configuration`
  amb dos elements opcionals (`applicationName`, `rootPackage`) per acceptar
  tant les formes d'atribut com les d'element: 178 elements i 720 files totals
  a la matriu. Els 51 tipus complexos són accessibles des d'almenys una arrel.
- El diagnòstic del 2026-12-01 va observar amb Celerio 6.0.25 que l'XML del cas
  no carrega l'etiqueta ni les column configs, i que el lookup continua buit
  fins que es reconstrueix l'índex. La regressió ja queda coberta per proves
  versionades amb els loaders de producció.
- `applicationName` i `rootPackage` dins `configuration` es poden llegir tant
  com a atributs com com a elements. JAXB els unifica a les mateixes propietats;
  el marshalling continua emetent la forma d'atribut.

## Objectiu i abast

### Inclòs

- Afegir proves de regressió a `celerio-engine` que exerceixin els loaders reals
  `CelerioLoader`, `MetadataLoader` i `CelerioPackConfigLoader`.
- Inventariar i provar totes les declaracions de `celerio.xsd`: elements,
  atributs, tipus complexos, tipus simples i valors enum.
- Corregir les omissions de binding/anotacions que la matriu trobi en qualsevol
  tipus Java vinculat a l'XSD, no només en els dos tipus de la reproducció.
- Alinear el mapping de `EntityConfig` i `ColumnConfig` amb l'estructura XML de
  referència: atributs, wrapper, noms dels elements i elements niats.
- Reconstruir l'índex de columnes després d'un unmarshal normal, preservant el
  comportament de `setColumnConfigs()` i `addColumnConfig()`.
- Provar que `EntityFactory` aplica els valors que ha carregat el model.
- Actualitzar la documentació tècnica de Celerio només si el comportament o el
  contracte XML requereixen aclariment.

### Exclòs

- Canvis a qualsevol aplicació consumidora, incloent-hi configuracions,
  plantilles, codi generat, React o React Admin.
- Canvis als contractes REST, bases de dades, serveis externs o entorns.
- Publicar o desplegar Celerio, actualitzar versions de consumidors o modificar
  repositoris d'artefactes.
- Canviar l'XSD o el format XML per adaptar-lo a les classes Java.
- Canvis aliens al binding de configuració i a les proves necessàries per
  demostrar-ne la correcció.

## Decisions tècniques

| Punt | Decisió per al pla |
|---|---|
| Model XML | Preservar `label` i `columnName` com a atributs; `columnConfigs` com a wrapper; acceptar `applicationName` i `rootPackage` tant com a atributs com com a elements. |
| Binding | Fer servir l'accés JAXB existent i mapar explícitament els atributs i elements que faltin. La implementació concreta es triarà en modificar el model, mantenint compatibilitat amb la resta de configuració. |
| Índex de columnes | Reconstruir-lo després de l'unmarshal, amb un callback JAXB o un mecanisme equivalent que s'executi en la càrrega real. |
| Validació d'entrada | Validar cada fixture amb el `celerio.xsd` local i després carregar-lo amb el loader de producció corresponent. Aquesta validació pertany a les proves; no canvia el comportament del marshaller de producció amb XML invàlid. |
| Cobertura de l'esquema | Mantenir una matriu completa de totes les declaracions XSD cap a tipus/propietats Java, loaders i asserts. Cap element, atribut o valor enum queda sense prova o excepció justificada. |
| XSD | Fer servir la còpia local descarregada i identificada pel SHA-256 registrat, ampliada amb els dos elements alternatius de `configuration`; les proves no dependran d'un checkout extern. |
| Lliurament | El resultat d'aquest pla és codi i proves a Celerio. La revisió, el merge i la publicació queden fora d'aquest pla. |

## Fases

### Fase 0 — Fixture i reproducció versionats

**Objectiu:** convertir la fallada observada en una prova determinista del
repositori Celerio.
**Dependències:** cap.

#### Tasques

- [x] Crear fixtures sota `celerio-engine/src/test/resources/xsd-compat/` per
  als tres elements arrel: `celerio`, `metadata` i `celerioPack`. Fer que
  cobreixin conjuntament tots els tipus complexos i tots els elements i
  atributs declarats a l'XSD; crear més d'un fixture quan hi hagi alternatives
  o cardinalitats que ho requereixin.
- [x] Afegir `celerio-engine/src/test/resources/xsd-compat/binding-matrix.csv`
  amb una fila per a cadascuna de les 51 declaracions de tipus complex, 23 de
  tipus simple, 178 d'elements, 215 d'atributs i 253 valors enum. Registrar-hi
  el path XML/tipus XSD, tipus/propietat Java, loader, fixture i assert; incloure
  també `minOccurs`/`maxOccurs` i els atributs required/default/fixed quan
  s'apliquin. Qualsevol declaració no representada al model ha de tenir una
  justificació explícita i revisable; no pot quedar com a camp omès.
- [x] Descarregar el recurs XSD de test des de la URL indicada a l'estat
  observat i registrar-ne la procedència i el checksum.
- [x] Crear `CelerioXsdCompatibilityTest` sota
  `celerio-engine/src/test/java` i carregar els tres fixtures amb els loaders
  reals `CelerioLoader`, `MetadataLoader` i `CelerioPackConfigLoader` i el
  context Spring de `applicationContext-celerio.xml`.
- [x] Crear `CelerioJaxbConfigurationTest` per al defecte de
  `EntityConfig`/`ColumnConfig`, incloent-hi `label`, el wrapper
  `columnConfigs`, dos `columnConfig` i l'associació niada.
- [x] Comprovar `EntityConfig.label`, mida de la llista, `ColumnConfig.label`,
  `columnName`, `searchResult`, `businessKey`, `selectLabel` i el resultat de
  `getColumnConfigByColumnName("name")`.
- [x] Incloure al fixture `labels/label` localitzat i una configuració
  d'associació niada; comprovar que continuen sent elements i no es confonen
  amb els atributs base.
- [x] Abans de cada unmarshal, validar tots els fixtures amb
  `SchemaFactory`/`Validator` i `celerio-engine/src/test/resources/celerio.xsd`;
  després carregar-los amb els loaders reals. Això comprova separadament
  conformitat XSD i binding JAXB per als tres elements arrel.
- [x] Afegir un cas negatiu amb un atribut desconegut o valor enum invàlid i
  comprovar que el validador XSD el rebutja abans de cridar cap loader.
- [x] Fer que `CelerioXsdCompatibilityTest` comprovi cada fila de la matriu:
  cap declaració d'element, atribut ni valor enum no pot quedar sense un assert
  de lectura o una excepció documentada.
- [x] Fer que el test llegeixi l'XSD i compari automàticament les declaracions
  amb la matriu. Si s'afegeix o es canvia un tipus, element, atribut, cardinalitat
  o enum sense actualitzar la matriu i les proves, el test ha de fallar.
- [x] Incloure al fixture de Celerio tots els 12 atributs i 9 elements
  d'`entityConfig`, i els 40 atributs i 14 elements de `columnConfig`, amb
  valors vàlids segons l'XSD. Incloure també els 253 valors enum en els casos
  corresponents; separar-los en fixtures si les alternatives ho exigeixen.
- [x] Després de carregar-los, assertar els valors de totes les declaracions
  inventariades als getters o propietats Java corresponents. No donar per bona
  la prova si només valida XML o només comprova absència d'excepcions.
- [x] Executar la prova abans de corregir el model. Registrar la fallada exacta
  dels asserts de binding/índex; una fallada de compilació o de context Spring
  no compta com a reproducció.

#### Comprovacions i criteri de sortida

- [x] `./mvnw -pl celerio-engine -Dtest=CelerioJaxbConfigurationTest,CelerioXsdCompatibilityTest test`
  - Resultat de reproducció esperat: la prova compila i falla en els valors o
    lookup que encara no es carreguen. Aquesta fallada és l'evidència esperada
    de la fase, no una fallada accidental del build.
- [x] Validar el fixture amb l'XSD de test i confirmar que no s'han canviat
  atributs per elements ni alterat l'estructura XML.

**Criteri de sortida:** fixture vàlid, prova reproduïble compilada i sortida de
fallada que identifica els camps afectats. La fase següent no comença si el
resultat observat és una fallada diferent.

### Fase 1 — Corregir el binding JAXB i l'índex

**Objectiu:** fer que el model carregui l'XML vàlid i deixi coherent la llista
amb el lookup.
**Dependències:** Fase 0 completada amb la fallada esperada registrada.

#### Tasques

- [x] Revisar cada fila de `xsd-compat/binding-matrix.csv` i alinear el mapping
  JAXB de totes les classes del model amb l'XSD complet: 51 tipus complexos,
  178 elements, 215 atributs i 253 valors enum. No limitar la correcció a
  `EntityConfig`/`ColumnConfig` ni als camps del fixture mínim.
- [x] Per a cada discrepància, afegir el mapping JAXB corresponent o documentar
  i provar que el camp és derivat/no s'ha de deserialitzar. No deixar cap
  declaració XSD silenciosament sense correspondència.
- [x] Mapar explícitament `EntityConfig.label`, el wrapper `columnConfigs` i
  els items `columnConfig`, preservant les propietats XML d'elements, wrappers
  i atributs a totes les classes cobertes per la matriu.
- [x] Preservar els elements niats i col·leccions declarats a l'XSD, inclosos
  `labels`, les configuracions d'associació, `metaAttributes` i les estructures
  de `metadata` i `celerioPack`.
- [x] Afegir el mecanisme de post-unmarshal necessari per reconstruir
  `columnConfigByColumnName` després que JAXB hagi omplert la llista. Conservar
  `setColumnConfigs()` i `addColumnConfig()` i el lookup insensible a
  majúscules/minúscules existent.
- [x] No afegir mapping al mapa derivat com a contingut XML serialitzable.
- [x] Fer round-trip de tots els fixtures pels loaders corresponents: unmarshal,
  marshal, validar cada XML serialitzat amb el mateix XSD i tornar-lo a llegir.
  Comparar totes les files de la matriu per detectar valors que es perden en
  serialitzar o rellegir.

#### Comprovacions i criteri de sortida

- [x] Reexecutar la prova dirigida:
  `./mvnw -pl celerio-engine -Dtest=CelerioJaxbConfigurationTest,CelerioXsdCompatibilityTest test`.
  - Esperat: passen tots els asserts d'esquema i binding, incloent-hi el lookup.
- [x] Executar les proves existents de `celerio-engine`:
  `./mvnw -pl celerio-engine test`.
  - Esperat: totes passen, incloses les proves de marshalling que cobreixen
    metadata, configuració i pack.
- [x] Comprovar separadament la càrrega de llista i lookup, incloent-hi una
  cerca amb majúscules/minúscules diferents.

**Criteri de sortida:** la prova de regressió, la matriu de cobertura de tot
l'XSD i tota la suite de `celerio-engine` passen; el lookup és correcte després
de la càrrega normal sense cridar manualment el setter des del test.

### Fase 2 — Verificar l'ús pel generador i el reactor

**Objectiu:** demostrar que la configuració carregada arriba al model que usa
`EntityFactory` i que els mòduls del plugin continuen integrats.
**Dependències:** Fase 1 completada.

#### Tasques

- [x] Afegir o ampliar una prova d'engine que carregui el fixture amb
  `CelerioLoader`, construeixi metadades mínimes de taula i columna, i comprovi
  que `EntityFactory` aplica l'etiqueta i els flags configurats.
- [x] Incloure una associació niada al cas d'integració i comprovar que arriba
  al model generat sense canviar-ne el mapping d'element.
- [x] Revisar el diff del model per confirmar que només canvia el binding i la
  reconstrucció de l'índex necessària per aquest defecte.

#### Comprovacions i criteri de sortida

- [x] Executar la suite completa del reactor Celerio:
  `./mvnw test`.
  - Esperat: tots els mòduls i proves passen.
- [x] Confirmar que els tres loaders de l'XSD (`CelerioLoader`, `MetadataLoader`
  i `CelerioPackConfigLoader`) carreguen els seus fixtures validats.
- [x] Confirmar que les proves d'integració detecten els valors configurats a
  `EntityFactory`, no només a l'objecte d'entrada JAXB.

**Criteri de sortida:** els tres loaders preserven totes les dades cobertes per
l'XSD, `EntityFactory` aplica els valors carregats i passa tota la suite del
reactor Celerio.

### Fase 3 — Documentació i tancament tècnic

**Objectiu:** deixar la implementació i les evidències descrites d'acord amb el
resultat provat.
**Dependències:** Fases 1 i 2 completades.

#### Tasques

- [x] Revisar la documentació: el format XML públic no canvia; aquest pla i la
  matriu registren el contracte i el binding corregit, així que no cal un canvi
  addicional al changelog.
- [x] Registrar en aquest pla les proves executades, resultats, fitxers
  modificats i qualsevol limitació observada.
- [x] Comprovar que no s'han incorporat artefactes temporals, còpies de
  projectes consumidors ni generació de codi al diff.

#### Comprovacions i criteri de sortida

- [x] Revisar `git diff --check` i `git status --short`.
- [x] Revisar el diff final per confirmar que només conté canvis de Celerio
  dins l'abast.

**Criteri de sortida:** suites aprovades, documentació alineada i diff limitat a
Celerio.

## Criteris d'acceptació

- [x] Un XML vàlid amb namespace Celerio carrega els atributs d'entitat i
  columna segons l'XSD de referència.
- [x] Els tres elements arrel de l'XSD es validen i es carreguen amb el loader
  corresponent.
- [x] Totes les 178 declaracions d'elements, 215 declaracions d'atributs i 253
  valors enum, a més dels 51 tipus complexos i 23 tipus simples, queden coberts
  a la matriu i a les proves o tenen una excepció justificada; no hi ha camps
  ignorats accidentalment per manca d'anotacions.
- [x] El wrapper `columnConfigs` carrega tots els elements `columnConfig`.
- [x] Les estructures niades, els `labels` localitzats i els valors funcionals
  de columna es preserven.
- [x] `getColumnConfigByColumnName()` retorna el valor correcte després d'un
  unmarshal normal i respecta el comportament existent de normalització.
- [x] `EntityFactory` aplica els valors carregats.
- [x] Les suites dels mòduls afectats passen.
- [x] El diff no inclou canvis a consumidors ni canvis de publicació.

## Riscos i condicions d'aturada

| Risc | Resposta |
|---|---|
| La branca `master` de la font externa pot canviar. | Mantenir el checksum del fitxer descarregat al pla i usar el recurs local versionat com a referència de les proves. |
| Les anotacions poden canviar serialització o compatibilitat amb altres XML. | Cobrir tant lectura com el marshalling existent i preservar elements niats abans de completar la fase 1. |
| JAXB pot omplir una llista sense cridar el setter. | Comprovar explícitament llista i índex amb el marshaller de producció de Celerio. |
| Un camp de l'XSD no té representació al model Java o el tipus no coincideix. | Aturar la fase i documentar el camp i l'impacte abans d'afegir conversions o canviar el format. |
| La prova d'integració necessita més infraestructura de la que ofereix `celerio-engine`. | Mantenir el cas al reactor Celerio i usar fixtures locals; no substituir-lo per una prova dependent d'un consumidor o servei extern. |

## Seguiment

| Data | Fase | Estat | Evidència |
|---|---|---|---|
| 2026-12-01 | Diagnòstic | Completat | Reproducció temporal: atributs i llista no carregats com s'espera; l'índex funciona quan es reconstrueix mitjançant setter. |
| 2026-12-01 | Revisió i abast | Completat | Confirmat que aquest checkout és Celerio 6.0.25; no contenia XSD abans de descarregar la còpia de referència. |
| 2026-12-01 | Fase 0, recurs XSD | Completat | Descarregat de `https://github.com/jaxio/celerio-angular-quickstart/blob/master/quickstart-conf/celerio.xsd`; SHA-256 `7eefd66b1fce214de2ab22f8410ef153db173a111de796367aacc0132348e48d`. |
| 2026-12-01 | Fases 0–3 | Completat | Tres fixtures validats amb `celerio.xsd` i carregats pels loaders reals; round-trip sense pèrdua; matriu completa de 718 declaracions; proves de `EntityFactory`; `./mvnw test` passa; `git diff --check` net. |
| 2026-12-02 | Compatibilitat de `configuration` | Completat | `applicationName` i `rootPackage` es llegeixen com a atributs o elements; l'XSD local i la matriu cobreixen 720 declaracions; proves dirigides i `./mvnw test` passen en ambdós checkouts. |
