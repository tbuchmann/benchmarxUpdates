/**
 */
package Uml;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Dependency</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.Dependency#getClient <em>Client</em>}</li>
 *   <li>{@link Uml.Dependency#getSupplier <em>Supplier</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getDependency()
 * @model
 * @generated
 */
public interface Dependency extends DirectedRelationship {
	/**
	 * Returns the value of the '<em><b>Client</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Client</em>' reference.
	 * @see #setClient(NamedElement)
	 * @see Uml.UmlPackage#getDependency_Client()
	 * @model required="true"
	 * @generated
	 */
	NamedElement getClient();

	/**
	 * Sets the value of the '{@link Uml.Dependency#getClient <em>Client</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Client</em>' reference.
	 * @see #getClient()
	 * @generated
	 */
	void setClient(NamedElement value);

	/**
	 * Returns the value of the '<em><b>Supplier</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Supplier</em>' reference.
	 * @see #setSupplier(NamedElement)
	 * @see Uml.UmlPackage#getDependency_Supplier()
	 * @model required="true"
	 * @generated
	 */
	NamedElement getSupplier();

	/**
	 * Sets the value of the '{@link Uml.Dependency#getSupplier <em>Supplier</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Supplier</em>' reference.
	 * @see #getSupplier()
	 * @generated
	 */
	void setSupplier(NamedElement value);

} // Dependency
