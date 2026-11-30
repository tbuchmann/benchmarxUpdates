/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EObject;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Element</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.Element#getOwnedComments <em>Owned Comments</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getElement()
 * @model abstract="true"
 * @generated
 */
public interface Element extends EObject {
	/**
	 * Returns the value of the '<em><b>Owned Comments</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Comment}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Comments</em>' containment reference list.
	 * @see Uml.UmlPackage#getElement_OwnedComments()
	 * @model containment="true"
	 * @generated
	 */
	EList<Comment> getOwnedComments();

} // Element
