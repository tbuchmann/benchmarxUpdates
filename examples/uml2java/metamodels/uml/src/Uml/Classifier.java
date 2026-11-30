/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Classifier</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.Classifier#getGeneralizations <em>Generalizations</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getClassifier()
 * @model abstract="true"
 * @generated
 */
public interface Classifier extends Type {
	/**
	 * Returns the value of the '<em><b>Generalizations</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Generalization}.
	 * It is bidirectional and its opposite is '{@link Uml.Generalization#getSpecific <em>Specific</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Generalizations</em>' containment reference list.
	 * @see Uml.UmlPackage#getClassifier_Generalizations()
	 * @see Uml.Generalization#getSpecific
	 * @model opposite="specific" containment="true"
	 * @generated
	 */
	EList<Generalization> getGeneralizations();

} // Classifier
