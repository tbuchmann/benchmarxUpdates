/**
 */
package Java;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Primitive Type</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.PrimitiveType#getKind <em>Kind</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getPrimitiveType()
 * @model
 * @generated
 */
public interface PrimitiveType extends Type {
	/**
	 * Returns the value of the '<em><b>Kind</b></em>' attribute.
	 * The literals are from the enumeration {@link Java.PrimitiveKind}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Kind</em>' attribute.
	 * @see Java.PrimitiveKind
	 * @see #setKind(PrimitiveKind)
	 * @see Java.JavaPackage#getPrimitiveType_Kind()
	 * @model required="true"
	 * @generated
	 */
	PrimitiveKind getKind();

	/**
	 * Sets the value of the '{@link Java.PrimitiveType#getKind <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Kind</em>' attribute.
	 * @see Java.PrimitiveKind
	 * @see #getKind()
	 * @generated
	 */
	void setKind(PrimitiveKind value);

} // PrimitiveType
