.SUFFIXES: # Delete the default suffixes

DIRS = \
	EJB-Jakarta-01-hello-stateless \
	EJB-Jakarta-11-hello-stateless-future \
	EJB-Jakarta-21-hello-stateful \
	EJB-Jakarta-31-entity-bean-example \
	EJB-Jakarta-32-entity-bean-example	

all:
	$(VOIRCOMM)for dir in $(DIRS); \
	do \
		(cd $$dir; \
		 mvn clean install; mvn clean; \
		 cd ..; \
		 zip -qr $$(basename $$dir).zip $$dir; \
		 test -d $(DIRTOPUBLISH)/Maven && mv $$(basename $$dir).zip $(DIRTOPUBLISH)/Maven); true; \
	done

packcode:
	$(VOIRCOMM)for dir in $(DIRS); \
	do \
		(cd $$dir; \
		 mvn install eclipse:eclipse -Dmaven.test.skip=true -DskipTests; mvn clean; \
		 cd ..; \
		 zip -qr $$(basename $$dir).zip $$dir; \
		 test -d $(DIRTOPUBLISH)/Maven && mv $$(basename $$dir).zip $(DIRTOPUBLISH)/Maven); true; \
	done

clean: cleanall

cleanall:
	$(VOIRCOMM)for dir in $(DIRS); \
	do \
		(cd $$dir; \
		 mvn clean eclipse:clean; \
		 cd ..; \
		 rm -f $$(basename $$dir).zip); \
	done

eclipse:
	$(VOIRCOMM)for dir in $(DIRS); \
	do \
		(cd $$dir; \
		 mvn eclipse:clean; mvn eclipse:eclipse); \
	done
