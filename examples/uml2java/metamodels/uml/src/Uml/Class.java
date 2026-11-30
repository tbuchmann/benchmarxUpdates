/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Class</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.Class#isIsAbstract <em>Is Abstract</em>}</li>
 *   <li>{@link Uml.Class#isIsFinalSpecialization <em>Is Final Specialization</em>}</li>
 *   <li>{@link Uml.Class#getOwnedAttributes <em>Owned Attributes</em>}</li>
 *   <li>{@link Uml.Class#getOwnedOperations <em>Owned Operations</em>}</li>
 *   <li>{@link Uml.Class#getNestedClassifiers <em>Nested Classifiers</em>}</li>
 *   <li>{@link Uml.Class#getOwnedReceptions <em>Owned Receptions</em>}</li>
 *   <li>{@link Uml.Class#getOwnedAssociations <em>Owned Associations</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getClass_()
 * @model
 * @generated
 */
public interface Class extends BehavioredClassifier {
	/**
	 * Returns the value of the '<em><b>Is Abstract</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Abstract</em>' attribute.
	 * @see #setIsAbstract(boolean)
	 * @see Uml.UmlPackage#getClass_IsAbstract()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsAbstract();

	/**
	 * Sets the value of the '{@link Uml.Class#isIsAbstract <em>Is Abstract</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Abstract</em>' attribute.
	 * @see #isIsAbstract()
	 * @generated
	 */
	void setIsAbstract(boolean value);

	/**
	 * Returns the value of the '<em><b>Is Final Specialization</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Final Specialization</em>' attribute.
	 * @see #setIsFinalSpecialization(boolean)
	 * @see Uml.UmlPackage#getClass_IsFinalSpecialization()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsFinalSpecialization();

	/**
	 * Sets the value of the '{@link Uml.Class#isIsFinalSpecialization <em>Is Final Specialization</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Final Specialization</em>' attribute.
	 * @see #isIsFinalSpecialization()
	 * @generated
	 */
	void setIsFinalSpecialization(boolean value);

	/**
	 * Returns the value of the '<em><b>Owned Attributes</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Property}.
	 * It is bidirectional and its opposite is '{@link Uml.Property#getClass_ <em>Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Attributes</em>' containment reference list.
	 * @see Uml.UmlPackage#getClass_OwnedAttributes()
	 * @see Uml.Property#getClass_
	 * @model opposite="class" containment="true"
	 * @generated
	 */
	EList<Property> getOwnedAttributes();

	/**
	 * Returns the value of the '<em><b>Owned Operations</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Operation}.
	 * It is bidirectional and its opposite is '{@link Uml.Operation#getClass_ <em>Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Operations</em>' containment reference list.
	 * @see Uml.UmlPackage#getClass_OwnedOperations()
	 * @see Uml.Operation#getClass_
	 * @model opposite="class" containment="true"
	 * @generated
	 */
	EList<Operation> getOwnedOperations();

	/**
	 * Returns the value of the '<em><b>Nested Classifiers</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Classifier}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Nested Classifiers</em>' containment reference list.
	 * @see Uml.UmlPackage#getClass_NestedClassifiers()
	 * @model containment="true"
	 * @generated
	 */
	EList<Classifier> getNestedClassifiers();

	/**
	 * Returns the value of the '<em><b>Owned Receptions</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Reception}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Receptions</em>' containment reference list.
	 * @see Uml.UmlPackage#getClass_OwnedReceptions()
	 * @model containment="true"
	 * @generated
	 */
	EList<Reception> getOwnedReceptions();

	/**
	 * Returns the value of the '<em><b>Owned Associations</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Association}.
	 * It is bidirectional and its opposite is '{@link Uml.Association#getOwningClass <em>Owning Class</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Associations</em>' containment reference list.
	 * @see Uml.UmlPackage#getClass_OwnedAssociations()
	 * @see Uml.Association#getOwningClass
	 * @model opposite="owningClass" containment="true"
	 * @generated
	 */
	EList<Association> getOwnedAssociations();

} // Class
