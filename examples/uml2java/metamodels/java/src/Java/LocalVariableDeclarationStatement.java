/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Local Variable Declaration Statement</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.LocalVariableDeclarationStatement#getType <em>Type</em>}</li>
 *   <li>{@link Java.LocalVariableDeclarationStatement#isIsFinal <em>Is Final</em>}</li>
 *   <li>{@link Java.LocalVariableDeclarationStatement#getFragments <em>Fragments</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getLocalVariableDeclarationStatement()
 * @model
 * @generated
 */
public interface LocalVariableDeclarationStatement extends Statement {
	/**
	 * Returns the value of the '<em><b>Type</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Null if the declaration uses 'var'.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Type</em>' containment reference.
	 * @see #setType(Type)
	 * @see Java.JavaPackage#getLocalVariableDeclarationStatement_Type()
	 * @model containment="true"
	 * @generated
	 */
	Type getType();

	/**
	 * Sets the value of the '{@link Java.LocalVariableDeclarationStatement#getType <em>Type</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Type</em>' containment reference.
	 * @see #getType()
	 * @generated
	 */
	void setType(Type value);

	/**
	 * Returns the value of the '<em><b>Is Final</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Final</em>' attribute.
	 * @see #setIsFinal(boolean)
	 * @see Java.JavaPackage#getLocalVariableDeclarationStatement_IsFinal()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsFinal();

	/**
	 * Sets the value of the '{@link Java.LocalVariableDeclarationStatement#isIsFinal <em>Is Final</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Final</em>' attribute.
	 * @see #isIsFinal()
	 * @generated
	 */
	void setIsFinal(boolean value);

	/**
	 * Returns the value of the '<em><b>Fragments</b></em>' containment reference list.
	 * The list contents are of type {@link Java.VariableDeclarationFragment}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Fragments</em>' containment reference list.
	 * @see Java.JavaPackage#getLocalVariableDeclarationStatement_Fragments()
	 * @model containment="true" required="true"
	 * @generated
	 */
	EList<VariableDeclarationFragment> getFragments();

} // LocalVariableDeclarationStatement
