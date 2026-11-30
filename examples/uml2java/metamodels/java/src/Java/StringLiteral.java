/**
 */
package Java;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>String Literal</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.StringLiteral#getValue <em>Value</em>}</li>
 *   <li>{@link Java.StringLiteral#isIsTextBlock <em>Is Text Block</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getStringLiteral()
 * @model
 * @generated
 */
public interface StringLiteral extends Expression {
	/**
	 * Returns the value of the '<em><b>Value</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Value</em>' attribute.
	 * @see #setValue(String)
	 * @see Java.JavaPackage#getStringLiteral_Value()
	 * @model
	 * @generated
	 */
	String getValue();

	/**
	 * Sets the value of the '{@link Java.StringLiteral#getValue <em>Value</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Value</em>' attribute.
	 * @see #getValue()
	 * @generated
	 */
	void setValue(String value);

	/**
	 * Returns the value of the '<em><b>Is Text Block</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Text Block</em>' attribute.
	 * @see #setIsTextBlock(boolean)
	 * @see Java.JavaPackage#getStringLiteral_IsTextBlock()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsTextBlock();

	/**
	 * Sets the value of the '{@link Java.StringLiteral#isIsTextBlock <em>Is Text Block</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Text Block</em>' attribute.
	 * @see #isIsTextBlock()
	 * @generated
	 */
	void setIsTextBlock(boolean value);

} // StringLiteral
