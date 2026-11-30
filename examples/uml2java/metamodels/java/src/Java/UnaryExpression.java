/**
 */
package Java;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Unary Expression</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.UnaryExpression#getOperator <em>Operator</em>}</li>
 *   <li>{@link Java.UnaryExpression#isIsPostfix <em>Is Postfix</em>}</li>
 *   <li>{@link Java.UnaryExpression#getOperand <em>Operand</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getUnaryExpression()
 * @model
 * @generated
 */
public interface UnaryExpression extends Expression {
	/**
	 * Returns the value of the '<em><b>Operator</b></em>' attribute.
	 * The literals are from the enumeration {@link Java.PrefixOperator}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Operator</em>' attribute.
	 * @see Java.PrefixOperator
	 * @see #setOperator(PrefixOperator)
	 * @see Java.JavaPackage#getUnaryExpression_Operator()
	 * @model required="true"
	 * @generated
	 */
	PrefixOperator getOperator();

	/**
	 * Sets the value of the '{@link Java.UnaryExpression#getOperator <em>Operator</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Operator</em>' attribute.
	 * @see Java.PrefixOperator
	 * @see #getOperator()
	 * @generated
	 */
	void setOperator(PrefixOperator value);

	/**
	 * Returns the value of the '<em><b>Is Postfix</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Postfix</em>' attribute.
	 * @see #setIsPostfix(boolean)
	 * @see Java.JavaPackage#getUnaryExpression_IsPostfix()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsPostfix();

	/**
	 * Sets the value of the '{@link Java.UnaryExpression#isIsPostfix <em>Is Postfix</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Postfix</em>' attribute.
	 * @see #isIsPostfix()
	 * @generated
	 */
	void setIsPostfix(boolean value);

	/**
	 * Returns the value of the '<em><b>Operand</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Operand</em>' containment reference.
	 * @see #setOperand(Expression)
	 * @see Java.JavaPackage#getUnaryExpression_Operand()
	 * @model containment="true" required="true"
	 * @generated
	 */
	Expression getOperand();

	/**
	 * Sets the value of the '{@link Java.UnaryExpression#getOperand <em>Operand</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Operand</em>' containment reference.
	 * @see #getOperand()
	 * @generated
	 */
	void setOperand(Expression value);

} // UnaryExpression
