package tirc.ma.dexipher_model;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import tirc.authority.Session;

public interface AssayModelPrivate extends AssayModel {

	void createAssay2(Session session, Assay assay);

	void deleteAssay(Session session, String assayId);

}