/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Association</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.Association#getMemberEnds <em>Member Ends</em>}</li>
 *   <li>{@link Uml.Association#getNavigableOwnedEnds <em>Navigable Owned Ends</em>}</li>
 *   <li>{@link Uml.Association#getOwningClass <em>Owning Class</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getAssociation()
 * @model
 * @generated
 */
public interface Association extends Relationship {
	/**
	 * Returns the value of the '<em><b>Member Ends</b></em>' reference list.
	 * The list contents are of type {@link Uml.Property}.
	 * It is bidirectional and its opposite is '{@link Uml.Property#getAssociation <em>Association</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Member Ends</em>' reference list.
	 * @see Uml.UmlPackage#getAssociation_MemberEnds()
	 * @see Uml.Property#getAssociation
	 * @model opposite="association" lower="2"
	 * @generated
	 */
	EList<Property> getMemberEnds();

	/**
	 * Returns the value of the '<em><b>Navigable Owned Ends</b></em>' reference list.
	 * The list contents are of type {@link Uml.Property}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Navigable Owned Ends</em>' reference list.
	 * @see Uml.UmlPackage#getAssociation_NavigableOwnedEnds()
	 * @model
	 * @generated
	 */
	EList<Property> getNavigableOwnedEnds();

	/**
	 * Returns the value of the '<em><b>Owning Class</b></em>' container reference.
	 * It is bidirectional and its opposite is '{@link Uml.Class#getOwnedAssociations <em>Owned Associations</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owning Class</em>' container reference.
	 * @see #setOwningClass(Uml.Class)
	 * @see Uml.UmlPackage#getAssociation_OwningClass()
	 * @see Uml.Class#getOwnedAssociations
	 * @model opposite="ownedAssociations" transient="false"
	 * @generated
	 */
	Uml.Class getOwningClass();

	/**
	 * Sets the value of the '{@link Uml.Association#getOwningClass <em>Owning Class</em>}' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Owning Class</em>' container reference.
	 * @see #getOwningClass()
	 * @generated
	 */
	void setOwningClass(Uml.Class value);

} // Association
