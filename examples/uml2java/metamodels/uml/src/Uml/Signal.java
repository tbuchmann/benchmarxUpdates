/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Signal</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.Signal#getOwnedAttributes <em>Owned Attributes</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getSignal()
 * @model
 * @generated
 */
public interface Signal extends Classifier {
	/**
	 * Returns the value of the '<em><b>Owned Attributes</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Property}.
	 * It is bidirectional and its opposite is '{@link Uml.Property#getSignal <em>Signal</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Attributes</em>' containment reference list.
	 * @see Uml.UmlPackage#getSignal_OwnedAttributes()
	 * @see Uml.Property#getSignal
	 * @model opposite="signal" containment="true"
	 * @generated
	 */
	EList<Property> getOwnedAttributes();

} // Signal
