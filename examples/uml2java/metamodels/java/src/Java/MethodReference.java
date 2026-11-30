/**
 */
package Java;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Method Reference</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.MethodReference#getTarget <em>Target</em>}</li>
 *   <li>{@link Java.MethodReference#getMethodName <em>Method Name</em>}</li>
 *   <li>{@link Java.MethodReference#isIsNew <em>Is New</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getMethodReference()
 * @model
 * @generated
 */
public interface MethodReference extends Expression {
	/**
	 * Returns the value of the '<em><b>Target</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Target</em>' containment reference.
	 * @see #setTarget(Expression)
	 * @see Java.JavaPackage#getMethodReference_Target()
	 * @model containment="true"
	 * @generated
	 */
	Expression getTarget();

	/**
	 * Sets the value of the '{@link Java.MethodReference#getTarget <em>Target</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Target</em>' containment reference.
	 * @see #getTarget()
	 * @generated
	 */
	void setTarget(Expression value);

	/**
	 * Returns the value of the '<em><b>Method Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Method Name</em>' attribute.
	 * @see #setMethodName(String)
	 * @see Java.JavaPackage#getMethodReference_MethodName()
	 * @model
	 * @generated
	 */
	String getMethodName();

	/**
	 * Sets the value of the '{@link Java.MethodReference#getMethodName <em>Method Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Method Name</em>' attribute.
	 * @see #getMethodName()
	 * @generated
	 */
	void setMethodName(String value);

	/**
	 * Returns the value of the '<em><b>Is New</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * True for constructor references like 'ArrayList::new'.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Is New</em>' attribute.
	 * @see #setIsNew(boolean)
	 * @see Java.JavaPackage#getMethodReference_IsNew()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsNew();

	/**
	 * Sets the value of the '{@link Java.MethodReference#isIsNew <em>Is New</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is New</em>' attribute.
	 * @see #isIsNew()
	 * @generated
	 */
	void setIsNew(boolean value);

} // MethodReference
