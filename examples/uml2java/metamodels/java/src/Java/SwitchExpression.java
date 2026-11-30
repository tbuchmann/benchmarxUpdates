/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Switch Expression</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.SwitchExpression#getSelector <em>Selector</em>}</li>
 *   <li>{@link Java.SwitchExpression#getCases <em>Cases</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getSwitchExpression()
 * @model
 * @generated
 */
public interface SwitchExpression extends Expression {
	/**
	 * Returns the value of the '<em><b>Selector</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Selector</em>' containment reference.
	 * @see #setSelector(Expression)
	 * @see Java.JavaPackage#getSwitchExpression_Selector()
	 * @model containment="true" required="true"
	 * @generated
	 */
	Expression getSelector();

	/**
	 * Sets the value of the '{@link Java.SwitchExpression#getSelector <em>Selector</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Selector</em>' containment reference.
	 * @see #getSelector()
	 * @generated
	 */
	void setSelector(Expression value);

	/**
	 * Returns the value of the '<em><b>Cases</b></em>' containment reference list.
	 * The list contents are of type {@link Java.SwitchCase}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Cases</em>' containment reference list.
	 * @see Java.JavaPackage#getSwitchExpression_Cases()
	 * @model containment="true"
	 * @generated
	 */
	EList<SwitchCase> getCases();

} // SwitchExpression
