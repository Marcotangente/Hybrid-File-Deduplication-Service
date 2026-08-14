A Java backend service providing a file deduplication API. This project demonstrates the use of design patterns to integrate three radically different deduplication engines under a single interface.

The architecture employs the Strategy Pattern, a Factory, and the Template Method to unify:

- Native C Engine: Integration of our high-performance C library (see [`fast-file-deduplication-c`](https://github.com/Marcotangente/Fast-File-Deduplication-Engine)) via Java Panama / Jextract.
- Visual Similarity Engine: Integration of OpenCV to group visually similar images.
- Exact Java Engine: Pure cryptographic hashing.

See written report for more details.

------

### ⚠️ Note on building:
This project depends on proprietary interfaces (filededup-interfaces) hosted on a private university GitLab registry. As a result, running `./gradlew build` directly will fail for external users without authentication tokens.
