/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EObject;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Switch Case</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.SwitchCase#isIsDefault <em>Is Default</em>}</li>
 *   <li>{@link Java.SwitchCase#isIsFallThrough <em>Is Fall Through</em>}</li>
 *   <li>{@link Java.SwitchCase#getLabels <em>Labels</em>}</li>
 *   <li>{@link Java.SwitchCase#getBody <em>Body</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getSwitchCase()
 * @model
 * @generated
 */
public interface SwitchCase extends EObject {
	/**
	 * Returns the value of the '<em><b>Is Default</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Default</em>' attribute.
	 * @see #setIsDefault(boolean)
	 * @see Java.JavaPackage#getSwitchCase_IsDefault()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsDefault();

	/**
	 * Sets the value of the '{@link Java.SwitchCase#isIsDefault <em>Is Default</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Default</em>' attribute.
	 * @see #isIsDefault()
	 * @generated
	 */
	void setIsDefault(boolean value);

	/**
	 * Returns the value of the '<em><b>Is Fall Through</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * False for arrow (->) case labels, true for colon-style labels.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Is Fall Through</em>' attribute.
	 * @see #setIsFallThrough(boolean)
	 * @see Java.JavaPackage#getSwitchCase_IsFallThrough()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsFallThrough();

	/**
	 * Sets the value of the '{@link Java.SwitchCase#isIsFallThrough <em>Is Fall Through</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Fall Through</em>' attribute.
	 * @see #isIsFallThrough()
	 * @generated
	 */
	void setIsFallThrough(boolean value);

	/**
	 * Returns the value of the '<em><b>Labels</b></em>' containment reference list.
	 * The list contents are of type {@link Java.Expression}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Labels</em>' containment reference list.
	 * @see Java.JavaPackage#getSwitchCase_Labels()
	 * @model containment="true"
	 * @generated
	 */
	EList<Expression> getLabels();

	/**
	 * Returns the value of the '<em><b>Body</b></em>' containment reference list.
	 * The list contents are of type {@link Java.Statement}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Body</em>' containment reference list.
	 * @see Java.JavaPackage#getSwitchCase_Body()
	 * @model containment="true"
	 * @generated
	 */
	EList<Statement> getBody();

} // SwitchCase
