# Biblioteca Digitala - Proiect PAO 2026

Aplicatie consola Java pentru gestionarea unei biblioteci digitale (tema 4 din cerinta).

## Cerinte acoperite

### Etapa I
- **12+ actiuni** in meniu (20 optiuni)
- **12 entitati**: Person, Member, Librarian, Author, Category, Publisher, LibraryItem, PhysicalBook, EBook, Loan, Review, Fine
- **Ierarhii**: Person -> Member/Author; Member -> Librarian; LibraryItem -> PhysicalBook/EBook
- **Colecții**: ArrayList, HashSet, HashMap, TreeSet, TreeMap
- **Interfețe**: Printable, Calculable
- **Enum**: LoanStatus, ItemFormat, MemberType
- **Excepții**: NotFoundException, InvalidInputException + try/catch in Main
- **Servicii** separate + clasa Main

### Etapa II
- **BD H2** (fisier `./data/biblioteca`)
- **CRUD** pentru: Author, Member, Category, Book, Loan, Review (6 entitati)
- **DAO** separat de Service
- **Singleton**: DatabaseManager, AuditService
- **Audit CSV**: `audit.csv` cu `nume_actiune,timestamp` (ISO-8601)

## Schema BD

| Tabel | Chei |
|-------|------|
| categories | PK id |
| publishers | PK id |
| authors | PK id |
| members | PK id, UNIQUE email |
| books | PK id, FK author_id, category_id, publisher_id |
| loans | PK id, FK member_id, book_id |
| reviews | PK id, FK book_id, member_id |
| fines | PK id, FK loan_id, member_id |

## Rulare

```bash
cd /Users/mihneavicol/FACULTATE/PAO/PROIECT
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn -q compile exec:java
```

Sau JAR:

```bash
mvn -q package
java -jar target/biblioteca-digitala-1.0.0.jar
```

## Date demo

La prima rulare se insereaza autori, membri, categorii si 2 carti (Maitreyi fizica, 1984 ebook).

## Exemple meniu

```
9  -> imprumut: membru 1, carte 1
10 -> returnare imprumut 1
6  -> cautare titlu "1984"
13 -> raport autori cu cele mai multe carti
```

Auditul se scrie in `audit.csv`.
