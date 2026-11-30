/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Interface</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.Interface#getOwnedAttributes <em>Owned Attributes</em>}</li>
 *   <li>{@link Uml.Interface#getOwnedOperations <em>Owned Operations</em>}</li>
 *   <li>{@link Uml.Interface#getNestedClassifiers <em>Nested Classifiers</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getInterface()
 * @model
 * @generated
 */
public interface Interface extends Classifier {
	/**
	 * Returns the value of the '<em><b>Owned Attributes</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Property}.
	 * It is bidirectional and its opposite is '{@link Uml.Property#getInterface <em>Interface</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Attributes</em>' containment reference list.
	 * @see Uml.UmlPackage#getInterface_OwnedAttributes()
	 * @see Uml.Property#getInterface
	 * @model opposite="interface" containment="true"
	 * @generated
	 */
	EList<Property> getOwnedAttributes();

	/**
	 * Returns the value of the '<em><b>Owned Operations</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Operation}.
	 * It is bidirectional and its opposite is '{@link Uml.Operation#getInterface <em>Interface</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Operations</em>' containment reference list.
	 * @see Uml.UmlPackage#getInterface_OwnedOperations()
	 * @see Uml.Operation#getInterface
	 * @model opposite="interface" containment="true"
	 * @generated
	 */
	EList<Operation> getOwnedOperations();

	/**
	 * Returns the value of the '<em><b>Nested Classifiers</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Classifier}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Nested Classifiers</em>' containment reference list.
	 * @see Uml.UmlPackage#getInterface_NestedClassifiers()
	 * @model containment="true"
	 * @generated
	 */
	EList<Classifier> getNestedClassifiers();

} // Interface
