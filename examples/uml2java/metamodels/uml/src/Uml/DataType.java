/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Data Type</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.DataType#getOwnedAttributes <em>Owned Attributes</em>}</li>
 *   <li>{@link Uml.DataType#getOwnedOperations <em>Owned Operations</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getDataType()
 * @model
 * @generated
 */
public interface DataType extends Classifier {
	/**
	 * Returns the value of the '<em><b>Owned Attributes</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Property}.
	 * It is bidirectional and its opposite is '{@link Uml.Property#getDataType <em>Data Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Attributes</em>' containment reference list.
	 * @see Uml.UmlPackage#getDataType_OwnedAttributes()
	 * @see Uml.Property#getDataType
	 * @model opposite="dataType" containment="true"
	 * @generated
	 */
	EList<Property> getOwnedAttributes();

	/**
	 * Returns the value of the '<em><b>Owned Operations</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Operation}.
	 * It is bidirectional and its opposite is '{@link Uml.Operation#getDataType <em>Data Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Owned Operations</em>' containment reference list.
	 * @see Uml.UmlPackage#getDataType_OwnedOperations()
	 * @see Uml.Operation#getDataType
	 * @model opposite="dataType" containment="true"
	 * @generated
	 */
	EList<Operation> getOwnedOperations();

} // DataType
