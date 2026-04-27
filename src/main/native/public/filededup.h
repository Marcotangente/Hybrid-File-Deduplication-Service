#ifndef __FILEDEDUP__
#define __FILEDEDUP__

typedef struct magic *FILEDEDUP;

/**
 * Initializes the FILEDEDUP.
 * @return A new FILEDEDUP instance, or NULL if memory allocation fails.
 */
FILEDEDUP FDInit(void);

/**
 * Adds the content of the file to the file duplication detector.
 * @retval 1 success
 * @retval 0 error
 */
int FDCheck(FILEDEDUP fd, char *filepath);

/**
 * Returns all the sets of identical files.
 * @return an array of size *length) which contains alls the sets.
 * Each set is terminated by a NULL value.
 */
char **FDDump(FILEDEDUP fd, int *length);

/**
 * Free the memory for the given Filededup instance.
 */
void FDFree(FILEDEDUP fd);

#endif
 
